// 26.3 ノードの common buildscript。既定の build.gradle.kts と同じ内容で、
// 版ごとの値は stonecutter.properties.toml の ["26.3"] から読む。
plugins {
    id("java-library")
    id("net.neoforged.moddev") version "2.0.148"
}

group = "com.kuronami.ricetomeetyou"
version = "${rootProject.property("version")}+${stonecutter.current.version}"

val requiredJava: JavaVersion = JavaVersion.toVersion(stonecutter.properties["deps.java"] as String)

java {
    toolchain.languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
}

neoForge {
    neoFormVersion = stonecutter.properties["deps.neoform"]
    val at = file("src/main/resources/META-INF/accesstransformer.cfg")
    if (at.exists()) accessTransformers.from(at.absolutePath)
}

// MDG の createMinecraftArtifacts は Stonecutter の生成先を走査するため、
// 生成タスクを先に走らせる（Gradle 9 の暗黙依存チェックを満たす）。
tasks.named("createMinecraftArtifacts") {
    mustRunAfter(tasks.named("stonecutterGenerate"))
}

repositories {
    mavenCentral()
    maven("https://api.modrinth.com/maven") {
        name = "Modrinth"
        content { includeGroup("maven.modrinth") }
    }
}

dependencies {
    compileOnly("org.spongepowered:mixin:0.8.5")
    compileOnly("io.github.llamalad7:mixinextras-common:0.3.5")
    annotationProcessor("io.github.llamalad7:mixinextras-common:0.3.5")
    compileOnly("maven.modrinth:geckolib:2s1O42FX")
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

configurations {
    testCompileClasspath {
        extendsFrom(configurations.compileClasspath.get())
    }
    testRuntimeClasspath {
        extendsFrom(configurations.runtimeClasspath.get())
    }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    testLogging {
        events("passed", "failed", "skipped")
    }
}
