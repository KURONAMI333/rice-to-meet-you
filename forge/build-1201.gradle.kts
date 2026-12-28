// 1.20.1 ノード。Forge 47.2.30 を legacyforge (moddev-gradle 2.0.142) で扱う / Java 17。
// 既存の neoforge ブランチとは plugin id が違う (net.neoforged.moddev.legacyforge)。
plugins {
    id("java-library")
    id("net.neoforged.moddev.legacyforge") version "2.0.142"
}

// 共有 resources (1.21+ の単数形) から 1.20.1 の複数形・forge 名前空間を作る。
// 適用先はこのノード (forge/versions/1.20.1) なので、出力は forge/versions/1.20.1/build/ 配下。
apply(from = rootProject.file("gradle/resources-1201.gradle.kts"))

val mcVersion = "1.20.1"
val mcVersionRange = "[1.20.1, 1.20.2)"
val forgeVersionNumber = "47.2.30"
val forgeLoaderRange = "[47,)"
val javaVersion = 17
val modId = rootProject.property("mod_id") as String

group = "com.kuronami.ricetomeetyou"
version = "${rootProject.property("version")}+$mcVersion"

// MOD のメタデータに載る版は接尾辞を持たない (mods.toml は "0.1.0")。
// project.version の接尾辞は jar のファイル名で帯を判別するためだけに要る。
val modVersion = rootProject.property("version") as String

base {
    archivesName = "$modId-forge-$mcVersion"
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
}

val kgJarPath = rootProject.file("../release-jars/kuronami_guide-2.2.0+forge-1.20.1.jar")
val kgLocalRepo = layout.buildDirectory.dir("kg-maven").get().asFile
val kgGroup = "com.kuronami.guide"
val kgArtifact = "kuronami_guide"
val kgVersion = kgJarPath.name.removeSuffix(".jar").replace(Regex("[^A-Za-z0-9._-]"), "-")
if (kgJarPath.isFile) {
    // legacyforge は flat な FileCollectionDependency を remap しないため、
    // ローカル Maven に置いて remap パイプラインへ乗せる (dev 実行時のみ)。
    val moduleDir = File(kgLocalRepo, "${kgGroup.replace('.', '/')}/$kgArtifact/$kgVersion")
    val repoJar = File(moduleDir, "$kgArtifact-$kgVersion.jar")
    val repoPom = File(moduleDir, "$kgArtifact-$kgVersion.pom")
    if (!repoJar.exists() || repoJar.length() != kgJarPath.length() || repoJar.lastModified() < kgJarPath.lastModified()) {
        moduleDir.mkdirs()
        kgJarPath.copyTo(repoJar, overwrite = true)
    }
    if (!repoPom.exists()) {
        repoPom.writeText(
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n" +
                "  <modelVersion>4.0.0</modelVersion>\n" +
                "  <groupId>$kgGroup</groupId>\n" +
                "  <artifactId>$kgArtifact</artifactId>\n" +
                "  <version>$kgVersion</version>\n" +
                "  <packaging>jar</packaging>\n" +
                "</project>\n"
        )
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
    if (kgJarPath.isFile) {
        maven { url = uri(kgLocalRepo) }
    }
    maven("https://maven.blamejared.com") {
        content { includeGroup("mezz.jei") }
    }
    // mixin 0.8.5-SNAPSHOT:processor は Sponge の snapshot リポにしか無い (mod-046 の forge と同じ)。
    maven("https://repo.spongepowered.org/repository/maven-public/") {
        content { includeGroupAndSubgroups("org.spongepowered") }
    }
    // EMI / Jade の API だけをコンパイル時に参照する (実行時は導入者だけが持つ)。
    maven("https://api.modrinth.com/maven") {
        content { includeGroup("maven.modrinth") }
    }
}

val commonPath = ":common:${stonecutter.current.project}"
evaluationDependsOn(commonPath)
val commonProject = project(commonPath)
val commonMain = commonProject.extensions.getByType<SourceSetContainer>()["main"]
val commonGenerate = commonProject.tasks.named("stonecutterGenerate")

sourceSets {
    create("gametest") {
        compileClasspath += sourceSets.main.get().output + sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().output
    }
}

legacyForge {
    enable {
        forgeVersion = "$mcVersion-$forgeVersionNumber"
        enabledSourceSets = setOf(sourceSets.main.get(), sourceSets.named("gametest").get())
    }
    validateAccessTransformers = true
    val at = commonProject.file("src/main/resources/META-INF/accesstransformer.cfg")
    if (at.exists()) accessTransformers.from(at.absolutePath)
    parchment {
        minecraftVersion = "1.20.1"
        mappingsVersion = "2023.09.03"
    }
    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
        create("${modId}_gametest") {
            sourceSet(sourceSets.named("gametest").get())
        }
    }
}

mixin {
    add(sourceSets.main.get(), "$modId.refmap.json")
    config("$modId.mixins.json")
}

dependencies {
    modImplementation("software.bernie.geckolib:geckolib-forge-1.20.1:4.8.6")
    modCompileOnly("software.bernie.geckolib:geckolib-forge-1.20.1:4.8.6")
    if (kgJarPath.isFile) {
        add("modImplementation", "$kgGroup:$kgArtifact:$kgVersion")
    }
    compileOnly("org.jetbrains:annotations:24.1.0")
    annotationProcessor("org.spongepowered:mixin:0.8.5-SNAPSHOT:processor")
    // JEI の API だけをコンパイル時に参照する (実行時は JEI 導入者だけが持つ)。
    compileOnly("mezz.jei:jei-1.20.1-common-api:15.20.0.116") { isTransitive = false }
    // EMI は任意。API だけをコンパイル時に参照し、配布 JAR には入れない。
    compileOnly("maven.modrinth:emi:1.1.24+1.20.1+forge")
    // Jade も任意。ツールチップの API だけをコンパイル時に参照する。
    compileOnly("maven.modrinth:jade:11.13.3+forge")
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(commonGenerate)
    source(commonMain.java.srcDirs)
    options.encoding = "UTF-8"
    // 移植中のエラーを一度に全部見るため、javac の上限を上げる。
    options.compilerArgs.addAll(listOf("-Xmaxerrs", "4000"))
}

tasks.named<JavaCompile>("compileGametestJava") {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xmaxerrs", "4000"))
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(commonGenerate)
    commonMain.resources.srcDirs.forEach { from(it) }
    // 群 B の変換タスク。差分パスだけを書くので、共有 resources の後に重ねる。
    from(tasks.named("generate1201Resources"))
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    // 1.21+ 専用のデータ形式を 1.20.1 の jar に入れない。
    // 共有 resources は 1.21+ の形（単数形ディレクトリ・jukebox_song・assets/items）で持ち、
    // 1.20.1 側は群 B の変換タスクが複数形で出す。
    exclude("data/*/jukebox_song/**")   // jukebox_song レジストリは 1.21 で追加
    exclude("assets/*/items/**")        // アイテムモデル定義は 1.21.4+
    exclude("data/*/advancement/**")    // 1.20.1 は advancements/
    exclude("data/*/recipe/**")         // 1.20.1 は recipes/
    exclude("data/*/loot_table/**")     // 1.20.1 は loot_tables/
    exclude("data/*/predicate/**")      // 1.20.1 は predicates/
    exclude("data/*/tags/block/**")     // 1.20.1 は tags/blocks/
    exclude("data/*/tags/item/**")      // 1.20.1 は tags/items/
    exclude("data/*/tags/fluid/**")     // 1.20.1 は tags/fluids/
    exclude("data/*/tags/entity_type/**")
    exclude("data/*/tags/game_event/**")
    exclude("data/*/neoforge/**")       // 1.20.1 は forge/biome_modifier/（変換タスクが出す）
    exclude("data/neoforge/**")         // global_loot_modifiers は forge/ へ移す

    val expandProps = mapOf(
        "version" to modVersion,
        "group" to project.group,
        "minecraft_version" to mcVersion,
        "minecraft_version_range" to mcVersionRange,
        "mod_name" to rootProject.property("mod_name"),
        "mod_author" to rootProject.property("mod_author"),
        "mod_id" to modId,
        "license" to rootProject.property("license"),
        "credits" to rootProject.property("credits"),
        "description" to rootProject.property("mod_description"),
        "forge_version" to forgeVersionNumber,
        // 下限は major まで（47.x の全版で動く API だけを使う）
        "forge_version_floor" to forgeVersionNumber.substringBefore("."),
        "forge_loader_version_range" to forgeLoaderRange,
        "java_version" to javaVersion
    )
    filesMatching(listOf("pack.mcmeta", "META-INF/mods.toml", "*.mixins.json")) {
        expand(expandProps)
    }
    inputs.properties(expandProps)
}

// Forge 47 が mixin config を探す経路は「MixinConfigs マニフェスト属性」か「mods.toml の [[mixins]]」の
// 2つだけで、1.20.1 の mods.toml は [[mixins]] を解さない。書かないと mixin が1つも読まれず、
// ビルドは緑のまま mixin ごと効かない jar が出る。
tasks.named<Jar>("jar") {
    manifest.attributes(mapOf(
        "MixinConfigs" to "$modId.mixins.json"
    ))
    // 原本の multiloader-common.gradle が jar に載せていた宣言。
    from(rootProject.file("LICENSE")) { rename { "${it}_" + rootProject.property("mod_name") } }
    manifest.attributes(mapOf(
        "Specification-Title" to rootProject.property("mod_name"),
        "Specification-Vendor" to rootProject.property("mod_author"),
        "Specification-Version" to modVersion,
        "Implementation-Title" to "forge",
        "Implementation-Version" to modVersion,
        "Implementation-Vendor" to rootProject.property("mod_author"),
        "Built-On-Minecraft" to mcVersion
    ))
}

// ─── dev 起動 (run 設定) ──────────────────────────────────────────────────
// Forge 47 の GameTestMain が行うのは、この 2 property を立てて通常の server Main へ
// 委譲することだけ。server() の ModLauncher / userdev 引数を保ったまま同じ分岐を通す。
legacyForge {
    runs {
        create("client") {
            client()
        }
        create("server") {
            server()
            programArguments.addAll("--nogui")
        }
        create("gameTestServer") {
            server()
            gameDirectory = file("run-gametest")
            sourceSet = sourceSets.named("gametest")
            loadedMods.set(setOf(mods.named(modId).get(), mods.named("${modId}_gametest").get()))
            systemProperty("forge.enableGameTest", "true")
            systemProperty("forge.gameTestServer", "true")
            systemProperty("forge.enabledGameTestNamespaces", modId)
        }
    }
}

tasks.register("printNodeInfo") {
    doLast {
        val loc = Class.forName("net.neoforged.moddevgradle.legacyforge.internal.LegacyForgeModDevPlugin")
            .protectionDomain.codeSource.location
        println("### node=${stonecutter.current.project} mc=$mcVersion forge=$forgeVersionNumber java=$javaVersion legacyforgeJar=$loc")
    }
}
