import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.plugins.ide.idea.model.IdeaModel

plugins {
    id("com.gradleup.shadow") version "9.2.2" apply false
    id("net.neoforged.moddev") version "2.0.148" apply false
    id("net.fabricmc.fabric-loom") version "1.19.3" apply false
}

tasks.named<Wrapper>("wrapper") {
    distributionType = Wrapper.DistributionType.BIN
}

fun prop(name: String): String = providers.gradleProperty(name).get()

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "idea")

    val javaVersion = prop("java_version").toInt()
    val libsPath = prop("libs_path")

    group = prop("mod_group")
    version = prop("mod_version")

    extensions.configure<JavaPluginExtension> {
        toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
        withSourcesJar()
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(javaVersion)
    }

    tasks.withType<Jar>().configureEach {
        archiveBaseName.set("${prop("mod_id")}-${project.name}-${prop("minecraft_version")}")
    }

    extensions.configure<IdeaModel> {
        module {
            isDownloadSources = true
            isDownloadJavadoc = true
        }
    }

    val shade = configurations.create("shade")
    configurations.named("implementation") { extendsFrom(shade) }

    dependencies {
        val lwjgl = prop("lwjgl_version")
        val jgltf = prop("jgltf_version")
        val jackson = prop("jackson_version")

        listOf(
            "", ":natives-windows", ":natives-windows-arm64",
            ":natives-linux", ":natives-linux-arm64",
            ":natives-macos", ":natives-macos-arm64"
        ).forEach {
            "shade"("org.lwjgl:lwjgl-tinyexr:$lwjgl$it") { isTransitive = false }
        }

        listOf(
            "com.googlecode.mp4parser:isoparser:${prop("isoparser_version")}",
            "de.javagl:jgltf-model:$jgltf",
            "de.javagl:jgltf-impl-v1:$jgltf",
            "de.javagl:jgltf-impl-v2:$jgltf",
            "com.fasterxml.jackson.core:jackson-core:$jackson",
            "com.fasterxml.jackson.core:jackson-annotations:$jackson",
            "com.fasterxml.jackson.core:jackson-databind:$jackson"
        ).forEach { "shade"(it) }
    }

    pluginManager.withPlugin("com.gradleup.shadow") {
        tasks.named<ShadowJar>("shadowJar") {
            configurations = listOf(shade)
            archiveClassifier.set("")

            relocate("com.fasterxml.jackson", "$libsPath.jackson")
            relocate("com.googlecode.mp4parser", "$libsPath.googlecode.mp4parser")
            relocate("com.coremedia.iso", "$libsPath.coremedia.iso")
            relocate("com.mp4parser", "$libsPath.mp4parser")
            relocate("org.mp4parser.aspectj", "$libsPath.mp4parser.aspectj")
            relocate("de.javagl.jgltf", "$libsPath.jgltf")
            mergeServiceFiles()

            exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
            exclude("module-info.class", "META-INF/versions/*/module-info.class")
        }

        tasks.named<Jar>("jar") { archiveClassifier.set("slim") }
        tasks.named("build") { dependsOn("shadowJar") }
    }

    pluginManager.withPlugin("maven-publish") {
        extensions.configure<PublishingExtension> {
            publications.register<MavenPublication>("mavenJava") {
                artifact(tasks.named("shadowJar"))
            }
            repositories {
                maven { url = uri(layout.projectDirectory.dir("repo")) }
            }
        }
    }
}
