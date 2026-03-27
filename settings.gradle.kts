pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.architectury.dev")
        maven("https://maven.minecraftforge.net")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.kikugie.dev/snapshots")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.6.1"
}

stonecutter {
    centralScript = "build.gradle.kts"
    kotlinController = true
    shared {
        fun mc(loader: String, vararg versions: String) {
            for (version in versions) vers("$version-$loader", version)
        }


        // TODO: 26.1 (requires seperate build script)
        mc("fabric", "1.16.5", "1.17.1", "1.19", "1.19.4", "1.20.1", "1.21.9", "1.21.11")
        mc("forge", "1.16.5", "1.17.1", "1.18.2", "1.19", "1.19.4", "1.20.1", "1.20.6", "1.21.6", "1.21.9", "1.21.11")
        mc("neoforge", "1.20.4", "1.20.6", "1.21.9", "1.21.11")

        vcsVersion = "1.16.5-fabric"
    }
    create(rootProject)
}

rootProject.name = "xyzcopy"