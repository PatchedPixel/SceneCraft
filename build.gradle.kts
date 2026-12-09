import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("com.gradleup.shadow") version "9.2.2" apply false
}

tasks.named<Wrapper>("wrapper") {
    distributionType = Wrapper.DistributionType.BIN
}

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "idea")

    val javaVersion = (project.property("java_version") as String).toInt()
    val modId = project.property("mod_id") as String
    val mcVersion = project.property("minecraft_version") as String
    val libsPath = project.property("libs_path") as String
    val lwjglVersion = project.property("lwjgl_version") as String
    val jgltfVersion = project.property("jgltf_version") as String
    val jacksonVersion = project.property("jackson_version") as String

    group = project.property("mod_group") as String
    version = project.property("mod_version") as String

    extensions.configure<JavaPluginExtension> {
        toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
        withSourcesJar()
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(javaVersion)
    }

    tasks.withType<Jar>().configureEach {
        archiveBaseName.set("$modId-${project.name}-$mcVersion")
    }

    extensions.configure<org.gradle.plugins.ide.idea.model.IdeaModel> {
        module {
            isDownloadSources = true
            isDownloadJavadoc = true
        }
    }

    val shade = configurations.create("shade")
    configurations.named("implementation") {
        extendsFrom(shade)
    }

    dependencies {
        fun shadeWithoutTransitive(notation: String) {
            val dependency = create(notation) as ModuleDependency
            dependency.isTransitive = false
            add("shade", dependency)
        }

        shadeWithoutTransitive("org.lwjgl:lwjgl-tinyexr:$lwjglVersion")
        listOf(
            "natives-windows",
            "natives-windows-arm64",
            "natives-linux",
            "natives-linux-arm64",
            "natives-macos",
            "natives-macos-arm64"
        ).forEach { shadeWithoutTransitive("org.lwjgl:lwjgl-tinyexr:$lwjglVersion:$it") }

        add("shade", "com.googlecode.mp4parser:isoparser:1.1.22")

        add("shade", "de.javagl:jgltf-model:$jgltfVersion")
        add("shade", "de.javagl:jgltf-impl-v1:$jgltfVersion")
        add("shade", "de.javagl:jgltf-impl-v2:$jgltfVersion")

        add("shade", "com.fasterxml.jackson.core:jackson-core:$jacksonVersion")
        add("shade", "com.fasterxml.jackson.core:jackson-annotations:$jacksonVersion")
        add("shade", "com.fasterxml.jackson.core:jackson-databind:$jacksonVersion")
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

            exclude("META-INF/*.SF")
            exclude("META-INF/*.DSA")
            exclude("META-INF/*.RSA")
            exclude("module-info.class")
            exclude("META-INF/versions/*/module-info.class")
        }

        tasks.named<Jar>("jar") {
            archiveClassifier.set("slim")
        }

        tasks.named("build") {
            dependsOn("shadowJar")
        }
    }
}
