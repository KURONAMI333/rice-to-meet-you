pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.7"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        version("1.21.1", "1.21.1")

        branch("common") {
            version("1.21.1", "1.21.1")
        }
        branch("neoforge") {
            version("1.21.1", "1.21.1").buildscript("build-neoforge.gradle.kts")
        }

        vcsVersion = "1.21.1"
    }
}

rootProject.name = "rice-to-meet-you"
