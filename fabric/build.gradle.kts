import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("net.fabricmc.fabric-loom")
    id("com.gradleup.shadow")
    `maven-publish`
}

evaluationDependsOn(":common")
val common = project(":common")

fun prop(name: String): String = providers.gradleProperty(name).get()
val modId = prop("mod_id")

repositories {
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${prop("minecraft_version")}")

    implementation("net.fabricmc:fabric-loader:${prop("fabric_loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${prop("fabric_api_version")}")
    implementation(common)

    // Test mod
    implementation("maven.modrinth:mOgUt4GM:xckkBHD5") // Mod Menu
    implementation("maven.modrinth:eXts2L7r:lXytLqWj") // Text Placeholder API
}

loom {
    accessWidenerPath.set(file("src/main/resources/$modId.accesswidener"))

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
            sourceSet(common.sourceSets.main.get())
        }
    }
}

tasks.processResources {
    dependsOn(common.tasks.named("processResources"))
    from(common.tasks.named("processResources"))
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    val props = listOf(
        "mod_id", "mod_name", "mod_description", "mod_license",
        "fabric_loader_version", "minecraft_version", "java_version"
    ).associateWith { prop(it) } + ("version" to prop("mod_version"))
    inputs.properties(props)
    filesMatching("fabric.mod.json") { expand(props) }
}

tasks.named<ShadowJar>("shadowJar") {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(common.sourceSets.main.get().output) {
        exclude("META-INF/accesstransformer.cfg")
    }
}

tasks.named<Jar>("sourcesJar") {
    from(common.sourceSets.main.get().allSource) {
        exclude("META-INF/accesstransformer.cfg")
    }
}
