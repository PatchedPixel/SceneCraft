plugins {
    id("net.neoforged.moddev") version "2.0.148"
}

val tempPlatform = sourceSets.create("tempPlatform")

neoForge {
    neoFormVersion = project.property("neoform_version") as String
    addModdingDependenciesTo(tempPlatform)
    accessTransformers.from(file("src/main/resources/META-INF/accesstransformer.cfg"))
}

repositories {
    mavenCentral()
    maven("https://api.modrinth.com/maven")
    maven("https://maven.fabricmc.net/")
}

dependencies {
    compileOnly(tempPlatform.output)

    compileOnly("net.fabricmc:sponge-mixin:0.17.5+mixin.0.8.7")
    compileOnly("io.github.llamalad7:mixinextras-common:0.5.5")

    compileOnly("maven.modrinth:YL57xq9U:Ag5S66CF") // Iris Shaders
    compileOnly("maven.modrinth:1bokaNcj:j2Xo3Dhc") // Xaero's Minimap
    compileOnly("maven.modrinth:9eGKb6K1:3rpCvvMZ") // Simple Voice Chat
}
