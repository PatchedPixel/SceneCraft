pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases")
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases")
        maven("https://libraries.minecraft.net/")
        maven("https://api.modrinth.com/maven")
    }
}

rootProject.name = "scenecraft"
include("common", "neoforge", "fabric")
