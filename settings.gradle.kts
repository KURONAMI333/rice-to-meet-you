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
        version("26.4", "26.4")
        version("26.3", "26.3")
        version("1.21.1", "1.21.1")
        version("1.20.1", "1.20.1")

        // モジュール = ブランチ。ノードごとに buildscript を差し替える (mod-046 と同じ形)。
        branch("common") {
            version("26.4", "26.4").buildscript("build-264.gradle.kts")
            version("26.3", "26.3").buildscript("build-263.gradle.kts")
            version("1.21.1", "1.21.1")
            // 1.20.1 は NeoForm が無いので legacyforge + parchment (Mojmap 名) の別 buildscript
            version("1.20.1", "1.20.1").buildscript("build-1201.gradle.kts")
        }
        branch("neoforge") {
            version("26.4", "26.4").buildscript("build-264.gradle.kts")
            version("26.3", "26.3").buildscript("build-263.gradle.kts")
            version("1.21.1", "1.21.1").buildscript("build-1211.gradle.kts")
        }
        branch("fabric") {
            version("26.4", "26.4").buildscript("build-264.gradle.kts")
            version("26.3", "26.3").buildscript("build-263.gradle.kts")
            version("1.21.1", "1.21.1").buildscript("build-1211.gradle.kts")
            version("1.20.1", "1.20.1").buildscript("build-1201.gradle.kts")
        }
        // 1.20.1 だけ NeoForge ではなく Forge 47.x なので別ブランチ
        branch("forge") {
            version("1.20.1", "1.20.1").buildscript("build-1201.gradle.kts")
        }

        vcsVersion = "1.21.1"
    }
}

rootProject.name = "rice-to-meet-you"
