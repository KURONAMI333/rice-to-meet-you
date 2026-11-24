// 1.20.1 用のデータ資源レイアウトを、共有 resources (1.21+ の単数形) からビルド時に作る。
// まだどのノードからも呼ばない (P9-4a / P9-4b が processResources から呼ぶ)。
// 呼び出し: apply(from = rootProject.file("gradle/resources-1201.gradle.kts"))
// 入力: washoku.resources.src (既定 common/src/main/resources)
// 出力: washoku.resources.1201.out (既定 build/generated-resources-1201)

val washoku1201Src: File = (project.findProperty("washoku.resources.src") as? String)
    ?.let { rootProject.file(it) }
    ?: rootProject.file("common/src/main/resources")
val washoku1201Out: File = (project.findProperty("washoku.resources.1201.out") as? String)
    ?.let { rootProject.file(it) }
    ?: layout.buildDirectory.dir("generated-resources-1201").get().asFile

// 1.20.1 は複数形、共有側は 1.21+ の単数形。ここでパスだけ置き換え、JSON の中身は触らない。
// worldgen / loot_modifiers / neoforge は 1.20.1 でも形が変わらないので対象外。
val washoku1201Plural = linkedMapOf(
    "recipe" to "recipes",
    "loot_table" to "loot_tables",
    "advancement" to "advancements",
    "predicate" to "predicates",
    "tags/item" to "tags/items",
    "tags/block" to "tags/blocks",
    "tags/fluid" to "tags/fluids",
    "tags/entity_type" to "tags/entity_types",
    "tags/game_event" to "tags/game_events"
)

val generate1201Resources = tasks.register("generate1201Resources") {
    group = "washoku resources"
    description = "Generate 1.20.1 plural-form data resources from the shared singular-form resources."
    inputs.dir(washoku1201Src)
    outputs.dir(washoku1201Out)

    doLast {
        washoku1201Out.mkdirs()
        var copied = 0
        washoku1201Src.walkTopDown().filter { it.isFile }.forEach { file ->
            val rel = file.relativeTo(washoku1201Src).path.replace('\\', '/')
            var outRel = rel
            washoku1201Plural.forEach { (from, to) ->
                outRel = outRel.replace(Regex("(^|/)${Regex.escape(from)}(/|$)")) {
                    "${it.groupValues[1]}${to}${it.groupValues[2]}"
                }
            }
            if (outRel != rel) {
                val dest = File(washoku1201Out, outRel)
                dest.parentFile.mkdirs()
                file.copyTo(dest, overwrite = true)
                copied++
            }
        }
        logger.lifecycle("generate1201Resources: $copied files -> ${washoku1201Out}")
    }
}
