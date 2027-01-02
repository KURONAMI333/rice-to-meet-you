import java.util.zip.ZipFile

// 1.21.1 ノード。ModDevGradle 2.0.148 / NeoForge 21.1.227 / Java 21。
plugins {
    id("java-library")
    id("net.neoforged.moddev") version "2.0.148"
}

val mcVersion = stonecutter.current.version
val mcVersionRange = "[$mcVersion]"
val neoforgeVersion = stonecutter.properties["deps.neoforge_version"] as String
val neoforgeLoaderRange = "[4,)"
val javaVersion = (stonecutter.properties["deps.java"] as String).toInt()
val modId = rootProject.property("mod_id") as String

group = "com.kuronami.ricetomeetyou"
version = "${rootProject.property("version")}+$mcVersion"

base {
    archivesName = "$modId-neoforge"
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
}

repositories {
    mavenCentral()
    maven("https://maven.blamejared.com") {
        name = "BlameJared"
        content {
            includeGroup("mezz.jei")
            includeGroup("net.mezzdev.config")
        }
    }
    maven("https://api.modrinth.com/maven") {
        name = "Modrinth"
        content {
            includeGroup("maven.modrinth")
        }
    }
    maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/") {
        name = "GeckoLib"
        content {
            includeGroup("software.bernie.geckolib")
            includeGroup("com.eliotlash.mclib")
        }
    }
}

dependencies {
    implementation("software.bernie.geckolib:geckolib-neoforge-1.21.1:4.8.4")
    compileOnly("mezz.jei:jei-1.21.1-neoforge:19.70.0.469")
    // EMI は任意。API だけをコンパイル時に参照し、配布 JAR には入れない。
    compileOnly("maven.modrinth:emi:1.1.24+1.21.1+neoforge")
    // Jade も任意。ツールチップの API だけをコンパイル時に参照する。
    compileOnly("maven.modrinth:jade:15.10.6+neoforge")
}

sourceSets {
    create("gametest") {
        compileClasspath += sourceSets.main.get().output + sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().output
    }
}

neoForge {
    version = neoforgeVersion
    val at = project(":common:${stonecutter.current.project}").file("src/main/resources/META-INF/accesstransformer.cfg")
    if (at.exists()) accessTransformers.from(at.absolutePath)
    addModdingDependenciesTo(sourceSets.named("gametest").get())
    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
        create("${modId}_gametest") {
            sourceSet(sourceSets.named("gametest").get())
        }
    }
    runs {
        val mainMod = mods.named(modId)
        val gametestMod = mods.named("${modId}_gametest")
        configureEach {
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
            loadedMods.set(setOf(mainMod.get()))
        }
        create("client") {
            client()
            loadedMods.set(setOf(mainMod.get()))
        }
        create("data") {
            data()
            programArguments.addAll("--mod", modId, "--all")
        }
        create("server") {
            server()
            gameDirectory = file("run-server")
            programArguments.addAll("--nogui")
        }
        create("gameTestServer") {
            type.set("gameTestServer")
            gameDirectory = file("run-gametest")
            sourceSet = sourceSets.named("gametest")
            loadedMods.set(setOf(mainMod.get(), gametestMod.get()))
        }
        // Farmer's Delight 同居時の回帰テスト (T1-07)。FD はこの run にだけ載せ、
        // 既存の runGameTestServer と出荷 jar には入れない。テストは
        // rice_to_meet_you_compat 名前空間に分けてあるため、既存 run では走らない。
        create("gameTestServerCompat") {
            type.set("gameTestServer")
            gameDirectory = file("run-gametest-compat")
            sourceSet = sourceSets.named("gametest")
            loadedMods.set(setOf(mainMod.get(), gametestMod.get()))
            systemProperty("neoforge.enabledGameTestNamespaces", "rice_to_meet_you_compat")
        }
    }
}

val commonPath = ":common:${stonecutter.current.project}"
evaluationDependsOn(commonPath)
val commonProject = project(commonPath)
val commonMain = commonProject.extensions.getByType<SourceSetContainer>()["main"]
val commonGenerate = commonProject.tasks.named("stonecutterGenerate")

tasks.named<JavaCompile>("compileJava") {
    dependsOn(commonGenerate)
    source(commonMain.java.srcDirs)
    options.encoding = "UTF-8"
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(commonGenerate)
    commonMain.resources.srcDirs.forEach { from(it) }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    val expandProps = mapOf(
        "version" to rootProject.property("version"),
        "group" to project.group,
        "minecraft_version" to mcVersion,
        "minecraft_version_range" to mcVersionRange,
        "mod_name" to rootProject.property("mod_name"),
        "mod_author" to rootProject.property("mod_author"),
        "mod_id" to modId,
        "license" to rootProject.property("license"),
        "credits" to rootProject.property("credits"),
        "description" to rootProject.property("mod_description"),
        "neoforge_version" to neoforgeVersion,
        // 下限は minor まで（開発に使ったパッチ版で古い 21.1.x / 26.3.x の利用者を弾かない）
        "neoforge_version_floor" to neoforgeVersion.split(".").take(2).joinToString("."),
        "neoforge_loader_version_range" to neoforgeLoaderRange,
        "kg_version_floor" to "3.0.0",
        "geckolib_version_range" to "[4.8,)",
        "java_version" to javaVersion,
        "logo_line" to "logoFile = \"rice_to_meet_you.png\""
    )
    filesMatching(listOf("pack.mcmeta", "META-INF/neoforge.mods.toml", "*.mixins.json")) {
        expand(expandProps)
    }
    inputs.properties(expandProps)
}

tasks.named("runServer") {
    doFirst {
        val dir = file("run-server")
        dir.mkdirs()
        File(dir, "eula.txt").writeText("eula=true\n")
        File(dir, "server.properties").writeText(
            "server-ip=127.0.0.1\n" +
            "online-mode=false\n" +
            "enforce-secure-profile=false\n" +
            "level-type=minecraft:flat\n" +
            "generator-settings={\"layers\":[{\"block\":\"minecraft:bedrock\",\"height\":1},{\"block\":\"minecraft:dirt\",\"height\":2},{\"block\":\"minecraft:grass_block\",\"height\":1}],\"biome\":\"minecraft:plains\"}\n" +
            "generate-structures=false\n"
        )
    }
}

configurations {
    create("localRuntime")
}
configurations.getByName("runtimeClasspath").extendsFrom(configurations.getByName("localRuntime"))

// ガイド MOD は dev 実行時のみクラスパスへ載せる (出荷 JAR には入れない)。
val kgJar = rootProject.file("../release-jars/kuronami_guide-3.0.0+neoforge-1.21.1.jar")
if (kgJar.isFile) {
    dependencies {
        add("localRuntime", files(kgJar))
    }
}
dependencies {
    add("gametestRuntimeOnly", "software.bernie.geckolib:geckolib-neoforge-1.21.1:4.8.4")
    if (kgJar.isFile) {
        add("gametestRuntimeOnly", files(kgJar))
    }
}

// Farmer's Delight の jar は runGameTestServerCompat の mods フォルダにだけ置く
// (出荷 jar と既存の runGameTestServer には入れない)。置き場は _tools/devmods を
// 基本とし、-PfarmersDelightJar=<path> で上書きできる。
val farmersDelightJar = listOfNotNull(
    project.findProperty("farmersDelightJar")?.toString()?.let { file(it) },
    rootProject.file("../_tools/devmods/FarmersDelight-1.21.1-1.3.4.jar"),
    rootProject.file("../../../_tools/devmods/FarmersDelight-1.21.1-1.3.4.jar"),
    file("${System.getProperty("user.home")}/dev/local/cache/packjars/27675ddfcb8cc37e6ea1ab6c15051c7949d94657-FarmersDelight-1.21.1-1.3.4.jar")
).firstOrNull { it.exists() }
if (farmersDelightJar != null) {
    // Candlelight の天板テスト用に、依存の揃う時だけ Architectury / Farm & Charm /
    // Candlelight も同じ run に載せる (3 本そろわなければ載せない)。
    val packjars = "${System.getProperty("user.home")}/dev/local/cache/packjars"
    val candlelightStack = listOf(
        listOf(
            rootProject.file("../_tools/devmods/008656a0702801174b8ec245ed7aad1921d6e9f1-architectury-13.0.11-neoforge.jar"),
            rootProject.file("../../../_tools/devmods/008656a0702801174b8ec245ed7aad1921d6e9f1-architectury-13.0.11-neoforge.jar"),
            file("$packjars/008656a0702801174b8ec245ed7aad1921d6e9f1-architectury-13.0.11-neoforge.jar")
        ),
        listOf(
            rootProject.file("../_tools/devmods/bd5ce6b1e47fc579ab62d0595bd9bea3d7fb8755-letsdo-farm_and_charm-neoforge-1.1.26.jar"),
            rootProject.file("../../../_tools/devmods/bd5ce6b1e47fc579ab62d0595bd9bea3d7fb8755-letsdo-farm_and_charm-neoforge-1.1.26.jar"),
            file("$packjars/bd5ce6b1e47fc579ab62d0595bd9bea3d7fb8755-letsdo-farm_and_charm-neoforge-1.1.26.jar")
        ),
        listOf(
            rootProject.file("../_tools/devmods/c8d223ba1455f168d67c1b5c69fe7ab6147e5b1e-letsdo-candlelight-neoforge-2.1.13.jar"),
            rootProject.file("../../../_tools/devmods/c8d223ba1455f168d67c1b5c69fe7ab6147e5b1e-letsdo-candlelight-neoforge-2.1.13.jar"),
            file("$packjars/c8d223ba1455f168d67c1b5c69fe7ab6147e5b1e-letsdo-candlelight-neoforge-2.1.13.jar")
        )
    ).mapNotNull { candidates -> candidates.firstOrNull { it.exists() } }
    val kaleidoscopeJar = listOfNotNull(
        project.findProperty("kaleidoscopeCookeryJar")?.toString()?.let { file(it) },
        rootProject.file("../_tools/devmods/kaleidoscopecookery-1.8.0-neoforge+mc1.21.1.jar"),
        rootProject.file("../../../_tools/devmods/kaleidoscopecookery-1.8.0-neoforge+mc1.21.1.jar")
    ).firstOrNull { it.exists() }
    val copyGameTestCompatMods = tasks.register<Sync>("copyGameTestCompatMods") {
        from(farmersDelightJar)
        if (candlelightStack.size == 3) {
            from(candlelightStack)
        } else {
            logger.warn("Candlelight stack incomplete (${candlelightStack.size}/3 jars); table test will fail")
        }
        if (kaleidoscopeJar != null) {
            from(kaleidoscopeJar)
        } else {
            logger.warn("kaleidoscopeCookeryJar not found; Kaleidoscope compat tests will fail")
        }
        into(file("run-gametest-compat/mods"))
    }
    tasks.named("runGameTestServerCompat") {
        dependsOn(copyGameTestCompatMods)
    }
} else {
    logger.warn("farmersDelightJar not found; runGameTestServerCompat will fail its tests")
}

if (rootProject.file("runclient-hosts.gradle").exists()) {
    apply(from = rootProject.file("runclient-hosts.gradle"))
}

val verifyNoTestScaffoldingInJar = tasks.register("verifyNoTestScaffoldingInJar") {
    group = "verification"
    description = "Fails if a shipped jar contains GameTest scaffolding (classes, framework references or test structures)."
    val archiveTasks = tasks.matching { it.name == "jar" || it.name == "remapJar" }
    dependsOn(archiveTasks)
    inputs.files(project.provider { archiveTasks.map { (it as Jar).archiveFile.get().asFile } })
    val stamp = layout.buildDirectory.file("reports/no-test-scaffolding/${project.name}.txt")
    outputs.file(stamp)

    doLast {
        val forbiddenReferences = listOf(
            "net/minecraft/gametest",
            "RegisterGameTestsEvent",
            "GameTestInstance",
            "GameTestHelper",
            "TEST_INSTANCE"
        )
        val testClassPattern = Regex(".*/[A-Za-z0-9_\$]*Tests?([\\\$][^/]*)?[.]class")
        val testDirPattern = Regex("(?i)(.*/)?tests?/.*")
        val structurePattern = Regex("data/[^/]+/structure/.*")
        val slicePattern = Regex("com/kuronami/ricetomeetyou/slice/.*")

        fun scan(archive: File): List<String> {
            val offences = mutableListOf<String>()
            ZipFile(archive).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    if (entry.isDirectory) continue
                    val name = entry.name
                    when {
                        name.lowercase().contains("gametest") -> offences.add("$name  (entry name)")
                        testDirPattern.matches(name) -> offences.add("$name  (test directory)")
                        testClassPattern.matches(name) -> offences.add("$name  (test class name)")
                        structurePattern.matches(name) -> offences.add("$name  (gametest structure template)")
                        slicePattern.matches(name) -> offences.add("$name  (slice-only source set)")
                        name.endsWith("neoforge.mods.toml") -> {
                            val text = zip.getInputStream(entry).use { String(it.readAllBytes(), charset("UTF-8")) }
                            if (text.contains("${modId}_slice")) {
                                offences.add("$name  (slice-only mod declaration)")
                            }
                        }
                        name.endsWith(".class") -> {
                            val bytes = zip.getInputStream(entry).use { it.readAllBytes() }
                            val text = String(bytes, charset("ISO-8859-1"))
                            val hit = forbiddenReferences.find { text.contains(it) }
                            if (hit != null) offences.add("$name  (references $hit)")
                        }
                    }
                }
            }
            return offences
        }

        val lines = mutableListOf<String>()
        val failures = mutableListOf<String>()
        archiveTasks.forEach { task ->
            val archive = (task as Jar).archiveFile.get().asFile
            val offences = scan(archive)
            if (offences.isEmpty()) {
                lines.add("OK ${archive.name}: no test scaffolding")
            } else {
                lines.add("FAIL ${archive.name}")
                offences.forEach { lines.add("  $it") }
                failures.add("${archive.name} ships test scaffolding:" + System.lineSeparator() +
                    offences.joinToString(System.lineSeparator()) { "  - $it" })
            }
        }
        val stampFile = stamp.get().asFile
        stampFile.parentFile.mkdirs()
        stampFile.writeText(lines.joinToString(System.lineSeparator()) + System.lineSeparator())
        if (failures.isEmpty()) {
            logger.lifecycle("verifyNoTestScaffoldingInJar: OK — ${project.path}")
        } else {
            throw GradleException(failures.joinToString(System.lineSeparator()))
        }
    }
}

tasks.named("check") {
    dependsOn(verifyNoTestScaffoldingInJar)
}
