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

        // モジュール = ブランチ。ノードごとに buildscript を差し替える (mod-046 と同じ形)。
        branch("common") {
            // 通常版は既定の build.gradle.kts を使う。1.20.1 を足す時に
            // version("1.20.1", "1.20.1").buildscript("build-1201.gradle.kts") を足せる。
            version("1.21.1", "1.21.1")
        }
        branch("neoforge") {
            version("1.21.1", "1.21.1").buildscript("build-1211.gradle.kts")
        }
        branch("fabric") {
            version("1.21.1", "1.21.1").buildscript("build-1211.gradle.kts")
        }

        vcsVersion = "1.21.1"
    }
}

rootProject.name = "rice-to-meet-you"
