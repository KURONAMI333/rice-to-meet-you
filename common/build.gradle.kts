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

repositories {
    mavenCentral()
    maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/") {
        content { includeGroup("software.bernie.geckolib") }
    }
}

dependencies {
    compileOnly("org.spongepowered:mixin:0.8.5")
    compileOnly("io.github.llamalad7:mixinextras-common:0.3.5")
    annotationProcessor("io.github.llamalad7:mixinextras-common:0.3.5")
    compileOnly("software.bernie.geckolib:geckolib-common-1.21.1:4.8.4")
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testRuntimeOnly("software.bernie.geckolib:geckolib-common-1.21.1:4.8.4")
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
