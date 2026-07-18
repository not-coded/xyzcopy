pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.minecraftforge.net")
        maven("https://maven.architectury.dev")
        maven("https://maven.kikugie.dev/releases")
        maven("https://maven.kikugie.dev/snapshots")
        maven("https://maven.parchmentmc.org")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.6"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        fun match(project: String, vararg loaders: String, version: String = project) {
            for (loader in loaders) version("$project-$loader", version).buildscript("build.$loader.gradle.kts")
        }

        match("1.16.5", "fabric", "forge")
        match("1.17.1", "fabric", "forge")
        match("1.18.2", "forge")
        match("1.19", "fabric", "forge")
        match("1.19.4", "fabric", "forge")
        match("1.20.1", "fabric", "forge")
        match("1.21.6", "forge")
        match("1.20.4", "neoforge")
        match("1.20.6", "neoforge", "forge")
        match("1.21.9", "fabric", "neoforge", "forge")
        match("1.21.11", "fabric", "neoforge", "forge")
        match("26.1", "fabric", "neoforge", "forge")
        match("26.2", "fabric", "neoforge", "forge")

        vcsVersion = "1.16.5-fabric"
    }
}

rootProject.name = "xyzcopy"

