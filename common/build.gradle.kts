plugins {
    id("net.neoforged.moddev")
}

fun prop(name: String): String = providers.gradleProperty(name).get()

neoForge {
    neoFormVersion = prop("neoform_version")
    //accessTransformers.from(file("src/main/resources/META-INF/accesstransformer.cfg"))
}

repositories {
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    compileOnly("net.fabricmc:sponge-mixin:${prop("mixin_version")}")
    compileOnly("io.github.llamalad7:mixinextras-common:${prop("mixinextras_version")}")

    compileOnly("maven.modrinth:YL57xq9U:Ag5S66CF") // Iris Shaders
    compileOnly("maven.modrinth:1bokaNcj:j2Xo3Dhc") // Xaero's Minimap
    compileOnly("maven.modrinth:9eGKb6K1:3rpCvvMZ") // Simple Voice Chat
}
