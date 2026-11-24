// 26.x 用のリソースを、共有 resources の 1.21.1 形からビルド時に作る。
// 26.x の items/<名前>.json は「モデルの写し」ではなくアイテム定義である点に注意。
//   モデル本体: assets/<ns>/models/item/<id>.json  (1.21.1 と同じ形。そのまま残す)
//   定義:       assets/<ns>/items/<id>.json        (このタスクが生成)
// 呼び出し: apply(from = rootProject.file("gradle/resources-26.gradle.kts"))

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

val washoku26Src: File = (project.findProperty("washoku.resources.src") as? String)
    ?.let { rootProject.file(it) }
    ?: rootProject.file("common/src/main/resources")
val washoku26Out: File = (project.findProperty("washoku.resources.26.out") as? String)
    ?.let { rootProject.file(it) }
    ?: layout.buildDirectory.dir("generated-resources-26").get().asFile

val washoku26ItemModel = Regex("^assets/([^/]+)/models/item/(.+)\\.json$")
val washoku26Parent = Regex("\"parent\"\\s*:\\s*\"([^\"]+)\"")
// 1.21.1 の overrides を持つ注文票は、26.x では range select property の
// range_dispatch に翻訳する（property = predicate の id、threshold = predicate の値）。
val washoku26OrderSheets = setOf("ichiran_ramen", "jiro_ramen")

val generate26Items = tasks.register("generate26Items") {
    group = "washoku resources"
    description = "Generate 26.x item definitions from the shared models/item/*.json."
    inputs.dir(washoku26Src)
    outputs.dir(washoku26Out)

    doLast {
        washoku26Out.mkdirs()
        var definitions = 0
        var blockModels = 0
        val slurper = JsonSlurper()

        fun orderDispatch(overrides: List<Map<String, Any>>, keys: List<String>, baseModel: String): Map<String, Any> {
            if (keys.isEmpty() || overrides.isEmpty()) {
                val leaf = if (overrides.isNotEmpty()) overrides[0]["model"] as String else baseModel
                return mapOf("type" to "minecraft:model", "model" to leaf)
            }
            val property = keys[0]
            val byValue = overrides.groupBy {
                ((it["predicate"] as Map<String, Any>)[property] as Number).toDouble()
            }
            val entries = byValue.toSortedMap().map { (threshold, group) ->
                mapOf("threshold" to threshold, "model" to orderDispatch(group, keys.drop(1), baseModel))
            }
            return mapOf(
                    "type" to "minecraft:range_dispatch",
                    "property" to property,
                    "fallback" to orderDispatch(emptyList(), keys.drop(1), baseModel),
                    "entries" to entries)
        }

        washoku26Src.walkTopDown().filter { it.isFile }.forEach { file ->
            val rel = file.relativeTo(washoku26Src).path.replace('\\', '/')
            val match = washoku26ItemModel.matchEntire(rel) ?: return@forEach
            val ns = match.groupValues[1]
            val id = match.groupValues[2]
            val text = file.readText(Charsets.UTF_8)
            val parent = washoku26Parent.find(text)?.groupValues?.get(1)
            // 26.x のブロックアイテムはブロックモデルを直接指す。
            // それ以外は models/item のジオメトリを指す（1.21.1 と同じ見た目）。
            val model = if (parent != null && parent.startsWith("$ns:block/")) {
                blockModels++
                parent
            } else {
                "$ns:item/$id"
            }
            val root = if (id in washoku26OrderSheets) slurper.parseText(text) as Map<String, Any> else emptyMap()
            @Suppress("UNCHECKED_CAST")
            val overrides = root["overrides"] as? List<Map<String, Any>>
            val modelNode = if (overrides != null) {
                @Suppress("UNCHECKED_CAST")
                val keys = (overrides.first()["predicate"] as Map<String, Any>).keys.toList()
                orderDispatch(overrides, keys, model)
            } else {
                mapOf("type" to "minecraft:model", "model" to model)
            }
            val definition = mapOf("model" to modelNode)
            val dest = File(washoku26Out, "assets/$ns/items/$id.json")
            dest.parentFile.mkdirs()
            dest.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(definition)) + "\n", Charsets.UTF_8)
            definitions++
        }
        logger.lifecycle("generate26Items: $definitions definitions ($blockModels block models) -> ${washoku26Out}")
    }
}

// 26.x の worldgen / spawn JSON は 1.21.1 と codec が異なる。
// 共有 resources（1.21.1 形）はそのままにして、26.x 用だけ変換して上書きする。
val washoku26DataOut: File = layout.buildDirectory.dir("generated-resources-26-data").get().asFile
val spawn26Re = Regex(
    "\"spawners\"\\s*:\\s*\\{\\s*\"type\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*" +
        "\"weight\"\\s*:\\s*(\\d+)\\s*,\\s*\"minCount\"\\s*:\\s*(\\d+)\\s*,\\s*" +
        "\"maxCount\"\\s*:\\s*(\\d+)\\s*\\}"
)

val generate26Data = tasks.register("generate26Data") {
    group = "washoku resources"
    description = "Convert 1.21.1 spawner/BlockState JSON to the 26.x codec format."
    inputs.dir(washoku26Src)
    outputs.dir(washoku26DataOut)

    doLast {
        var spawnFiles = 0
        var stateFiles = 0
        val dataSlurper = JsonSlurper()
        washoku26Src.walkTopDown().filter { it.isFile }.forEach { file ->
            val rel = file.relativeTo(washoku26Src).path.replace('\\', '/')
            if (!rel.startsWith("data/")) return@forEach
            val original = file.readText(Charsets.UTF_8)
            var text = original
            if (rel.contains("/biome_modifier/") && rel.endsWith("_spawns.json")) {
                text = spawn26Re.replace(text) { match ->
                    val (type, weight, minCount, maxCount) = match.destructured
                    "\"spawners\": {\"type\": \"$type\", \"weight\": $weight, " +
                        "\"count\": {\"type\": \"minecraft:uniform\", " +
                        "\"min_inclusive\": $minCount, \"max_inclusive\": $maxCount}}"
                }
                if (text != original) spawnFiles++
            }
            val beforeState = text
            if (rel.contains("/worldgen/")) {
                text = text.replace("\"Name\":", "\"id\":")
                    .replace("\"minecraft:simple_state_provider\"", "\"minecraft:simple\"")
                if (text != beforeState) stateFiles++
            }
            // 26.x の configured feature は worldgen/feature レジストリで、config を
            // ルートへ平坦化した形を取る（1.21.1 の {"type":..,"config":{..}} とは別）。
            val destRel = if (rel.contains("/worldgen/configured_feature/")) {
                val root = dataSlurper.parseText(text) as MutableMap<String, Any>
                val config = root.remove("config") as? Map<String, Any>
                if (config != null) root.putAll(config)
                text = JsonOutput.prettyPrint(JsonOutput.toJson(root)) + "\n"
                rel.replace("/worldgen/configured_feature/", "/worldgen/feature/")
            } else rel
            if (text != original || destRel != rel) {
                val dest = File(washoku26DataOut, destRel)
                dest.parentFile.mkdirs()
                dest.writeText(text, Charsets.UTF_8)
            }
        }
        logger.lifecycle("generate26Data: $spawnFiles spawner + $stateFiles worldgen JSON -> ${washoku26DataOut}")
    }
}
