import java.util.zip.ZipFile

// 1.20.1 ノード。fabric-loom 1.14.10 / Java 17。
// loom は 1.21.1 と同じ版にする: 版を分けると共有サービス (remap) が classloader を跨いで壊れる。
plugins {
    id("java-library")
    id("fabric-loom") version "1.14.10"
}

// 共有 resources (1.21+ の単数形) から 1.20.1 の複数形・forge 名前空間を作る (forge と共通の変換)。
// Fabric は data/<ns>/forge/** を読まないが、差分パスだけを重ねるので害は無い。
apply(from = rootProject.file("gradle/resources-1201.gradle.kts"))

val mcVersion = stonecutter.current.version
val fabricLoaderVersion = stonecutter.properties["deps.fabric_loader"] as String
val fabricApiVersion = stonecutter.properties["deps.fabric_api"] as String
val javaVersion = (stonecutter.properties["deps.java"] as String).toInt()
val modId = rootProject.property("mod_id") as String
val modVersion = rootProject.property("version") as String

val jeiVersion = "15.74.0.234"
val emiVersion = "1.1.24+1.20.1+fabric"
val jadeVersion = "11.13.3+fabric"
// Fabric Loader 0.16.9 の区間 [1.20.1,1.20.2) は 1.20.1 を不一致にするため、>=/< の並記にする。
val minecraftVersionRange = ">=1.20.1 <1.20.2"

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
    maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/") {
        name = "GeckoLib"
        content {
            includeGroup("software.bernie.geckolib")
            includeGroup("com.eliotlash.mclib")
        }
    }
}

val kgJar = rootProject.file("../release-jars/kuronami_guide-2.2.0+fabric-1.20.1.jar")

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:$fabricLoaderVersion")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    modImplementation("software.bernie.geckolib:geckolib-fabric-1.20.1:4.8.6")
    if (kgJar.isFile) {
        modLocalRuntime(files(kgJar))
    }

    // 連携MODのAPIだけをコンパイル時に参照する (配布JARには入れない)。
    compileOnly("mezz.jei:jei-$mcVersion-common-api:$jeiVersion") { isTransitive = false }
    modCompileOnly("maven.modrinth:emi:$emiVersion")
    modCompileOnly("maven.modrinth:jade:$jadeVersion")

    compileOnly("io.github.llamalad7:mixinextras-common:0.3.5")
    annotationProcessor("io.github.llamalad7:mixinextras-common:0.3.5")
    // common の一部が javax.annotation.Nullable (JSR-305) を使う。Fabric 側の compile classpath には無いので足す。
    compileOnly("com.google.code.findbugs:jsr305:3.0.2")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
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
    // 群 B の変換タスク。差分パスだけを書くので、共有 resources の後に重ねる。
    from(tasks.named("generate1201Resources"))
    // 1.21+ 専用のデータ形式は 1.20.1 の jar に入れない。1.20.1 の形は群 B の変換タスクが出す。
    exclude("data/*/jukebox_song/**")
    exclude("assets/*/items/**")
    exclude("data/*/advancement/**")
    exclude("data/*/recipe/**")
    exclude("data/*/loot_table/**")
    exclude("data/*/predicate/**")
    exclude("data/*/tags/block/**")
    exclude("data/*/tags/item/**")
    exclude("data/*/tags/fluid/**")
    exclude("data/*/tags/entity_type/**")
    exclude("data/*/tags/game_event/**")
    exclude("data/neoforge/**")
    exclude("data/*/neoforge/**")
    exclude("META-INF/accesstransformer.cfg")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    val expandProps = mapOf(
        "version" to modVersion,
        "group" to project.group,
        "minecraft_version" to mcVersion,
        "minecraft_version_range" to minecraftVersionRange,
        "minecraft_version_constraint" to minecraftVersionRange,
        "p9_mixins_1201" to ",\n    \"FallDamageEffectMixin\",\n    \"SteadyLiverExplosionMixin\",\n    \"WakameBreathMixin\"",
        "fabric_version" to fabricApiVersion,
        "fabric_loader_version" to fabricLoaderVersion,
        "kg_version_floor" to "2.2.0",
        "geckolib_fabric_range" to ">=4.8",
        "mod_name" to rootProject.property("mod_name"),
        "mod_author" to rootProject.property("mod_author"),
        "mod_id" to modId,
        "license" to rootProject.property("license"),
        "credits" to rootProject.property("credits"),
        "description" to rootProject.property("mod_description"),
        "java_version" to javaVersion,
        "emi_entrypoint" to "",
        "emi_suggest" to "",
        "range_select_mixin" to "",
        "empty_ingredient_mixin" to "",
        "fabric_effect_tooltip_mixin" to ",\n    \"EffectTooltipMixin\""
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
