import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("net.neoforged.moddev")
    id("com.gradleup.shadow")
    `maven-publish`
}

evaluationDependsOn(":common")
val common = project(":common")

fun prop(name: String): String = providers.gradleProperty(name).get()
val modId = prop("mod_id")

sourceSets.main {
    resources {
        srcDir("src/generated/resources")
        exclude("**/.cache")
    }
}

neoForge {
    version = prop("neoforge_version")
    //accessTransformers.from(common.file("src/main/resources/META-INF/accesstransformer.cfg"))

    runs {
        create("client") { client() }
        create("server") {
            server()
            programArgument("--nogui")
        }
        create("gameTestServer") { type = "gameTestServer" }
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
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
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
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    compileOnly(common)
}

tasks.processResources {
    dependsOn(common.tasks.named("processResources"))
    val props = listOf(
        "mod_id", "mod_version", "mod_name", "mod_description", "mod_license",
        "minecraft_version", "minecraft_version_range", "neoforge_version_range"
    ).associateWith { prop(it) }
    inputs.properties(props)
    filesMatching("META-INF/neoforge.mods.toml") { expand(props) }
}

tasks.named<ShadowJar>("shadowJar") {
    from(common.sourceSets.main.get().output)
}

tasks.named<Jar>("sourcesJar") {
    from(common.sourceSets.main.get().allSource)
}
