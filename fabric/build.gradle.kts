import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("net.fabricmc.fabric-loom") version "1.19.3"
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
val loaderVersion = project.property("fabric_loader_version") as String
val fabricApiVersion = project.property("fabric_api_version") as String
val javaVersion = project.property("java_version") as String

repositories {
    maven("https://api.modrinth.com/maven")
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")

    implementation("net.fabricmc:fabric-loader:$loaderVersion")
    implementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")

    implementation(common)

    // Test mod
    implementation("maven.modrinth:mOgUt4GM:xckkBHD5")
    implementation("maven.modrinth:eXts2L7r:lXytLqWj")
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

    val props = mapOf(
        "mod_id" to modId,
        "version" to modVersion,
        "mod_name" to modName,
        "mod_description" to modDescription,
        "mod_license" to modLicense,
        "fabric_loader_version" to loaderVersion,
        "minecraft_version" to mcVersion,
        "java_version" to javaVersion
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") {
        expand(props)
    }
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
