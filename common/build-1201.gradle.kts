// 1.20.1 ノード。legacyforge (moddev-gradle 2.0.142) / parchment (Mojmap 名) / Java 17。
// NeoForm が無い 1.20.1 は net.neoforged.moddev ではなく legacyforge plugin id を使う
// (mod-046 の common/build-1201.gradle.kts を写し元にした形)。
plugins {
    id("java-library")
    id("net.neoforged.moddev.legacyforge") version "2.0.142"
}

group = "com.kuronami.ricetomeetyou"
version = "${rootProject.property("version")}+${stonecutter.current.version}"

java {
    toolchain.languageVersion = JavaLanguageVersion.of(17)
}

legacyForge {
    version = "1.20.1-" + (stonecutter.properties["deps.forge"] as String)
    val at = file("src/main/resources/META-INF/accesstransformer.cfg")
    if (at.exists()) accessTransformers.from(at.absolutePath)
    parchment {
        minecraftVersion = stonecutter.properties["deps.parchment_mc"] as String
        mappingsVersion = stonecutter.properties["deps.parchment"] as String
    }
}

repositories {
    mavenCentral()
    maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/") {
        content {
            includeGroup("software.bernie.geckolib")
            includeGroup("com.eliotlash.mclib")
        }
    }
}

dependencies {
    compileOnly("org.spongepowered:mixin:0.8.5")
    compileOnly("io.github.llamalad7:mixinextras-common:0.3.5")
    annotationProcessor("io.github.llamalad7:mixinextras-common:0.3.5")
    modCompileOnly("software.bernie.geckolib:geckolib-forge-1.20.1:4.8.6")
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testCompileOnly("software.bernie.geckolib:geckolib-forge-1.20.1:4.8.6")
    testRuntimeOnly("software.bernie.geckolib:geckolib-forge-1.20.1:4.8.6")
}

configurations {
    testCompileClasspath {
        extendsFrom(configurations.compileClasspath.get())
    }
    testRuntimeClasspath {
        extendsFrom(configurations.runtimeClasspath.get())
    }
}

// Stonecutter が版差を展開する generated ディレクトリを legacyforge も読むため、順序を明示する。
tasks.named("createMinecraftArtifacts") {
    mustRunAfter(tasks.named("stonecutterGenerate"))
}

tasks.named<JavaCompile>("compileJava") {
    // 版差のエラーを1回で全部見るため (1.20.1 ノードだけ。他ノードは既定の 100 のまま)
    options.compilerArgs.add("-Xmaxerrs")
    options.compilerArgs.add("1000")
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    testLogging {
        events("passed", "failed", "skipped")
    }
}
