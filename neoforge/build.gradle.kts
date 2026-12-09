import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("net.neoforged.moddev") version "2.0.148"
    id("com.gradleup.shadow")
    `maven-publish`
}

evaluationDependsOn(":common")
val common = project(":common")

val modId = project.property("mod_id") as String
val modVersion = project.property("mod_version") as String
val modName = project.property("mod_name") as String
val modDescription = project.property("mod_description") as String
val modLicense = project.property("mod_license") as String
val mcVersion = project.property("minecraft_version") as String
val mcVersionRange = project.property("minecraft_version_range") as String
val neoForgeVersion = project.property("neoforge_version") as String
val neoForgeVersionRange = project.property("neoforge_version_range") as String

sourceSets.main {
    resources {
        srcDir("src/generated/resources")
        exclude("src/generated/**/.cache")
    }
}

neoForge {
    version = neoForgeVersion
    accessTransformers.from(common.file("src/main/resources/META-INF/accesstransformer.cfg"))

    runs {
        create("client") {
            client()
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }
        create("server") {
            server()
            programArgument("--nogui")
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }
        create("gameTestServer") {
            type = "gameTestServer"
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }
        create("data") {
            clientData()
            programArguments.addAll(
                "--mod", modId,
                "--all",
                "--output", file("src/generated/resources/").absolutePath,
                "--existing", file("src/main/resources/").absolutePath
            )
        }
        configureEach {
            systemProperty("neoforge.logging.markers", "REGISTRIES")
            logLevel = org.slf4j.event.Level.DEBUG
        }
    }

    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
            sourceSet(common.sourceSets.main.get())
        }
    }

    ideSyncTask(tasks.named("processResources"))
}

repositories {
    mavenCentral()
    maven("https://api.modrinth.com/maven")
}

dependencies {
    compileOnly(common)
    compileOnly("maven.modrinth:gvQqBUqZ:yFgsHdZQ")
}

tasks.processResources {
    dependsOn(common.tasks.named("processResources"))
    val props = mapOf(
        "mod_id" to modId,
        "mod_version" to modVersion,
        "mod_name" to modName,
        "mod_description" to modDescription,
        "mod_license" to modLicense,
        "minecraft_version" to mcVersion,
        "minecraft_version_range" to mcVersionRange,
        "neoforge_version_range" to neoForgeVersionRange
    )
    inputs.properties(props)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(props)
    }
}

tasks.named<ShadowJar>("shadowJar") {
    from(common.sourceSets.main.get().output)
}

tasks.named<Jar>("sourcesJar") {
    from(common.sourceSets.main.get().allSource)
}

publishing {
    publications {
        register<MavenPublication>("mavenJava") {
            artifact(tasks.named("shadowJar"))
        }
    }
    repositories {
        maven {
            url = uri(file("repo"))
        }
    }
}
