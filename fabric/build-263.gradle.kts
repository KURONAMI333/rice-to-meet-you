import java.util.zip.ZipFile

// 26.3 ノード。fabric-loom 1.16.3 / Java 25。MC 26.x は難読化解除済みで mappings 宣言は不要。
apply(from = rootProject.file("gradle/resources-26.gradle.kts"))
plugins {
    id("java-library")
    id("net.fabricmc.fabric-loom") version "1.16.3"
}

val mcVersion = stonecutter.current.version
val mcVersionRange = "[26.3,26.4)"
val fabricLoaderVersion = stonecutter.properties["deps.fabric_loader"] as String
val fabricApiVersion = stonecutter.properties["deps.fabric_api"] as String
val javaVersion = (stonecutter.properties["deps.java"] as String).toInt()
val modId = rootProject.property("mod_id") as String
val modVersion = rootProject.property("version") as String

group = "com.kuronami.ricetomeetyou"
version = "$modVersion+$mcVersion"

base {
    archivesName = "$modId-fabric-$mcVersion"
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
}

repositories {
    mavenCentral()
    maven("https://maven.blamejared.com") {
        name = "BlameJared"
        content { includeGroup("mezz.jei") }
    }
    maven("https://api.modrinth.com/maven") {
        name = "Modrinth"
        content { includeGroup("maven.modrinth") }
    }
}

// 26.3 ガイド連携の dev 実行時のみ載せる (出荷 JAR には入れない)。
val kgJar = rootProject.file("../release-jars/kuronami_guide-2.6.1+fabric-26.3.jar")

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    // 26.x は難読化解除済み。mappings 宣言は不要 (mod-003 の fabric-26.3 と同じ)。
    implementation("net.fabricmc:fabric-loader:$fabricLoaderVersion")
    implementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    implementation("maven.modrinth:geckolib:kSxHvs99")
    if (kgJar.isFile) {
        runtimeOnly(files(kgJar))
    }

    // 連携MODのAPIだけをコンパイル時に参照する (配布JARには入れない)。
    compileOnly("mezz.jei:jei-26.3-common-api:31.17.0.108") { isTransitive = false }
    compileOnly("maven.modrinth:jade:26.3.5+fabric")

    compileOnly("io.github.llamalad7:mixinextras-common:0.3.5")
    annotationProcessor("io.github.llamalad7:mixinextras-common:0.3.5")
    compileOnly("com.google.code.findbugs:jsr305:3.0.2")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

// EMI 連携は 1.21.1 専用。26.3 には EMI が無いためソースごと除外する（#172、NeoForge と同じ）。
sourceSets.main.get().java.exclude("com/kuronami/ricetomeetyou/emi/**")

val commonPath = ":common:${stonecutter.current.project}"
evaluationDependsOn(commonPath)
val commonProject = project(commonPath)
val commonMain = commonProject.extensions.getByType<SourceSetContainer>()["main"]
val commonGenerate = commonProject.tasks.named("stonecutterGenerate")

tasks.named<JavaCompile>("compileJava") {
    dependsOn(commonGenerate)
    source(commonMain.java.srcDirs)
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xmaxerrs", "3000", "-Xmaxwarns", "3000"))
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(commonGenerate, "generate26Items", "generate26Data")
    from(layout.buildDirectory.dir("generated-resources-26-data"))
    commonMain.resources.srcDirs.forEach { from(it) }
    from(layout.buildDirectory.dir("generated-resources-26"))
    // NeoForge 専用のデータは Fabric JAR に入れない (biome modifier / global loot modifier)。
    exclude("data/neoforge/**")
    exclude("data/*/neoforge/**")
    exclude("META-INF/accesstransformer.cfg")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    val expandProps = mapOf(
        "version" to modVersion,
        "group" to project.group,
        "minecraft_version" to mcVersion,
        "minecraft_version_range" to mcVersionRange,
        "minecraft_version_constraint" to "~" + mcVersion,
        "p9_mixins_1201" to "",
        "fabric_version" to fabricApiVersion,
        "fabric_loader_version" to fabricLoaderVersion,
        "kg_version_floor" to "2.2.0",
        "geckolib_fabric_range" to ">=5.5",
        "mod_name" to rootProject.property("mod_name"),
        "mod_author" to rootProject.property("mod_author"),
        "mod_id" to modId,
        "license" to rootProject.property("license"),
        "credits" to rootProject.property("credits"),
        "description" to rootProject.property("mod_description"),
        "java_version" to javaVersion,
        "emi_entrypoint" to "",
        "emi_suggest" to "",
        "range_select_mixin" to ",\n    \"RangeSelectPropertiesMixin\"",
        "empty_ingredient_mixin" to ",\n    \"EmptyIngredientMixin\"",
        "fabric_effect_tooltip_mixin" to ",\n    \"FabricEffectTooltipMixin\",\n    \"ContainerScreenAccessor\""
    )
    filesMatching(listOf("pack.mcmeta", "fabric.mod.json", "*.mixins.json")) {
        expand(expandProps)
    }
    inputs.properties(expandProps)
}

if (rootProject.file("runclient-hosts.gradle").exists()) {
    apply(from = rootProject.file("runclient-hosts.gradle"))
}

val verifyNoTestScaffoldingInJar = tasks.register("verifyNoTestScaffoldingInJar") {
    group = "verification"
    description = "Fails if a shipped jar contains GameTest scaffolding or classes of other mods."
    val archiveTasks = tasks.matching { it.name == "jar" || it.name == "remapJar" }
    dependsOn(archiveTasks)
    inputs.files(project.provider { archiveTasks.map { it.property("archiveFile") } })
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
        val otherMods = listOf("mezz/jei/", "dev/emi/", "snownee/jade/", "net/fabricmc/fabric/", "org/objectweb/asm/")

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
                        otherMods.any { name.startsWith(it) } -> offences.add("$name  (other mod class)")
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
            @Suppress("UNCHECKED_CAST")
            val archive = (task.property("archiveFile") as org.gradle.api.provider.Provider<RegularFile>).get().asFile
            val offences = scan(archive)
            if (offences.isEmpty()) {
                lines.add("OK ${archive.name}: no test scaffolding or other mod classes")
            } else {
                lines.add("FAIL ${archive.name}")
                offences.forEach { lines.add("  $it") }
                failures.add("${archive.name} ships forbidden entries:" + System.lineSeparator() +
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
