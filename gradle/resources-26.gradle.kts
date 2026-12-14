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
val washoku26SpawnEggs = mapOf("wagyu_spawn_egg" to (-14804192 to -3425376), "tuna_spawn_egg" to (-14136712 to -1654214), "bonito_spawn_egg" to (-12952960 to -3615522), "mackerel_spawn_egg" to (-13734284 to -3090212), "yellowtail_spawn_egg" to (-12160118 to -2113206), "sea_bream_spawn_egg" to (-2725013 to -860960), "eel_spawn_egg" to (-13749464 to -4673928), "octopus_spawn_egg" to (-5750212 to -1785944), "shrimp_spawn_egg" to (-2594748 to -866126))

// Tier 2 の条件付きレシピは相手MODの 26.3 版が無いため 26.3 の jar へ入れない。
// generate26Data で生成しないだけでは共有 resources がそのままコピーされてしまうので、
// ProcessResources 側でも除外する (generate26Data の条件判定と二重に守る)。
tasks.withType<ProcessResources>().configureEach {
    exclude("data/create/recipe/milling/rice_to_meet_you_*.json")
    exclude("data/botanypots/recipe/rice_to_meet_you/**")
    exclude("data/rice_to_meet_you/recipe/prep_table/udon_noodles_from_farm_and_charm_dough.json")
}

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
            if (id == "washoku_spawn_egg_template") return@forEach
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
            var modelNode = if (overrides != null) {
                @Suppress("UNCHECKED_CAST")
                val keys = (overrides.first()["predicate"] as Map<String, Any>).keys.toList()
                orderDispatch(overrides, keys, model)
            } else {
                mapOf("type" to "minecraft:model", "model" to model)
            }
            val spawnEgg = washoku26SpawnEggs[id]
            if (spawnEgg != null) {
                modelNode = mapOf(
                        "type" to "minecraft:model",
                        "model" to "$ns:item/washoku_spawn_egg_template",
                        "tints" to listOf(
                                mapOf("type" to "minecraft:constant", "value" to spawnEgg.first),
                                mapOf("type" to "minecraft:constant", "value" to spawnEgg.second)))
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
        washoku26DataOut.deleteRecursively()
        var spawnFiles = 0
        var stateFiles = 0
        var patchFiles = 0
        var recipeFiles = 0
        val dataSlurper = JsonSlurper()
        // 26.x の Material/Ingredient は 1.21.1 の {"item": id} / {"tag": id} を
        // 受け付けず、素の id / "#tag" 文字列を要求する。結果の {"id":..} は同じ。
        fun convertIngredient(node: Any?): Any? = when (node) {
            is Map<*, *> -> {
                @Suppress("UNCHECKED_CAST")
                val map = node as Map<String, Any?>
                if (map.size == 1 && map["item"] is String) {
                    map["item"]
                } else if (map.size == 1 && map["tag"] is String) {
                    "#${map["tag"]}"
                } else {
                    map.mapValues { (_, value) -> convertIngredient(value) }
                }
            }
            is List<*> -> node.map { convertIngredient(it) }
            else -> node
        }
        // 26.x は random_patch が無い。バニラ 26.3 の patch_sugar_cane と同じく、配置側へ
        // count(tries) + offset(台形 ±spread。1.21.1 の nextInt(s+1)-nextInt(s+1) と同じ分布) + 内側の配置
        // を足し、feature 本体は内側の feature にする。
        val patches = mutableMapOf<String, Map<String, Any>>()
        washoku26Src.walkTopDown().filter { it.isFile && it.path.replace('\\', '/').contains("/worldgen/configured_feature/") }.forEach { file ->
            @Suppress("UNCHECKED_CAST")
            val root = dataSlurper.parseText(file.readText(Charsets.UTF_8)) as Map<String, Any>
            if (root["type"] == "minecraft:random_patch") {
                val rel = file.relativeTo(washoku26Src).path.replace('\\', '/')
                val ns = rel.removePrefix("data/").substringBefore('/')
                val name = rel.substringAfter("/worldgen/configured_feature/").removeSuffix(".json")
                @Suppress("UNCHECKED_CAST")
                patches["$ns:$name"] = root["config"] as Map<String, Any>
            }
        }
        fun trapezoid(spread: Int): Map<String, Any> =
            mapOf("type" to "minecraft:trapezoid", "min" to -spread, "max" to spread, "plateau" to 0)
        fun flattenFeature(node: Map<String, Any>): Map<String, Any> {
            val out = LinkedHashMap<String, Any>()
            out["type"] = node["type"]!!
            @Suppress("UNCHECKED_CAST")
            (node["config"] as? Map<String, Any>)?.let { out.putAll(it) }
            return out
        }
        washoku26Src.walkTopDown().filter { it.isFile }.forEach { file ->
            val rel = file.relativeTo(washoku26Src).path.replace('\\', '/')
            if (!rel.startsWith("data/")) return@forEach
            val original = file.readText(Charsets.UTF_8)
            var text = original
            if (rel.contains("/recipe/") && rel.endsWith(".json")) {
                @Suppress("UNCHECKED_CAST")
                val root = dataSlurper.parseText(original) as Map<String, Any?>
                // Tier 2 の条件付きレシピの相手MODは 26.3 版が存在しない
                // (Modrinth で create / botany-pots / farm_and_charm の 26.3 を確認できず)。
                // 存在しない版へは入れない。Aquaculture だけ 26.3 NeoForge 版があるが
                // レシピファイルは足していないため対象外。
                @Suppress("UNCHECKED_CAST")
                val condMods = ((root["neoforge:conditions"] as? List<Any?>) ?: emptyList<Any?>())
                    .mapNotNull { (it as? Map<*, *>)?.get("modid")?.toString() }
                if (condMods.any { it in setOf("create", "botanypots", "farm_and_charm") }) {
                    return@forEach
                }
                @Suppress("UNCHECKED_CAST")
                val converted = convertIngredient(root) as Map<String, Any>
                text = JsonOutput.prettyPrint(JsonOutput.toJson(converted)) + "\n"
                recipeFiles++
            }
            // Bakery / Vinery / Candlelight の 26.3 版は確認できないため、26.3 のタグからも外す。
            // 外し忘れても required:false で無害だが、存在しない版には入れない方針に合わせる。
            if (rel == "data/rice_to_meet_you/tags/block/table_surfaces.json"
                || rel == "data/rice_to_meet_you/tags/block/heat_sources.json") {
                @Suppress("UNCHECKED_CAST")
                val tagRoot = dataSlurper.parseText(text) as MutableMap<String, Any?>
                @Suppress("UNCHECKED_CAST")
                val values = (tagRoot["values"] as? List<Any?>) ?: emptyList<Any?>()
                val kept = values.filter { entry ->
                    val id = when (entry) {
                        is String -> entry
                        is Map<*, *> -> entry["id"]?.toString()
                        else -> null
                    }
                    id == null || !(id.startsWith("bakery:") || id.startsWith("vinery:")
                        || id.startsWith("candlelight:") || id.startsWith("#candlelight:"))
                }
                if (kept.size != values.size) {
                    tagRoot["values"] = kept
                    text = JsonOutput.prettyPrint(JsonOutput.toJson(tagRoot)) + "\n"
                }
            }
            // 26.x の進捗 display.background は textures/ と .png 無しの sprite id 形。
            // recipe_unlocked 条件も 1.21.1 の "recipe" から 26.x の "recipes" へ変わる。
            if (rel.contains("/advancement/") && rel.endsWith(".json")) {
                text = text.replace(Regex("\"recipe\"\\s*:\\s*\""), "\"recipes\": \"")
                text = Regex("\"background\"\\s*:\\s*\"([^\"]+)\"").replace(text) { match ->
                    var bg = match.groupValues[1]
                    val colon = bg.indexOf(':')
                    if (colon >= 0 && bg.substring(colon + 1).startsWith("textures/")) {
                        bg = bg.substring(0, colon + 1) + bg.substring(colon + 1).removePrefix("textures/")
                    }
                    if (bg.endsWith(".png")) bg = bg.removeSuffix(".png")
                    "\"background\": \"$bg\""
                }
            }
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
                    .replace("\"Properties\":", "\"properties\":")
                    .replace("\"minecraft:simple_state_provider\"", "\"minecraft:simple\"")
                if (text != beforeState) stateFiles++
            }
            // 26.x の configured feature は worldgen/feature レジストリで、config を
            // ルートへ平坦化した形を取る（1.21.1 の {"type":..,"config":{..}} とは別）。
            if (rel.contains("/worldgen/placed_feature/")) {
                @Suppress("UNCHECKED_CAST")
                val root = dataSlurper.parseText(text) as MutableMap<String, Any>
                val patch = patches[root["feature"] as? String]
                if (patch != null) {
                    @Suppress("UNCHECKED_CAST")
                    val inner = dataSlurper.parseText(JsonOutput.toJson(patch["feature"])
                        .replace("\"Name\":", "\"id\":").replace("\"Properties\":", "\"properties\":")
                        .replace("\"minecraft:simple_state_provider\"", "\"minecraft:simple\"")) as Map<String, Any>
                    val xz = (patch["xz_spread"] as? Number)?.toInt() ?: 7
                    val y = (patch["y_spread"] as? Number)?.toInt() ?: 3
                    @Suppress("UNCHECKED_CAST")
                    val placement = (root["placement"] as? List<Any> ?: emptyList()).toMutableList()
                    placement += mapOf("type" to "minecraft:count", "count" to ((patch["tries"] as? Number)?.toInt() ?: 128))
                    placement += mapOf("type" to "minecraft:offset", "x" to trapezoid(xz), "y" to trapezoid(y), "z" to trapezoid(xz))
                    @Suppress("UNCHECKED_CAST")
                    placement.addAll(inner["placement"] as? List<Any> ?: emptyList())
                    root["placement"] = placement
                    text = JsonOutput.prettyPrint(JsonOutput.toJson(root)) + "\n"
                    patchFiles++
                }
            }
            val destRel = if (rel.contains("/worldgen/configured_feature/")) {
                @Suppress("UNCHECKED_CAST")
                var root = dataSlurper.parseText(text) as MutableMap<String, Any>
                if (root["type"] == "minecraft:random_patch") {
                    @Suppress("UNCHECKED_CAST")
                    val inner = (root["config"] as Map<String, Any>)["feature"] as Map<String, Any>
                    @Suppress("UNCHECKED_CAST")
                    root = flattenFeature(inner["feature"] as Map<String, Any>).toMutableMap()
                    patchFiles++
                } else {
                    val config = root.remove("config") as? Map<String, Any>
                    if (config != null) root.putAll(config)
                }
                text = JsonOutput.prettyPrint(JsonOutput.toJson(root)) + "\n"
                rel.replace("/worldgen/configured_feature/", "/worldgen/feature/")
            } else rel
            if (text != original || destRel != rel) {
                val dest = File(washoku26DataOut, destRel)
                dest.parentFile.mkdirs()
                dest.writeText(text, Charsets.UTF_8)
            }
        }
        // 26.x has no WandererTradesEvent: seed trades are VILLAGER_TRADE
        // datapack entries joined through the vanilla common tag. The Java
        // registration cannot reach that datapack registry, so emit both from
        // the same crop list the registration reads.
        val modCrops = rootProject.file("common/src/main/java/com/kuronami/ricetomeetyou/world/ModCrops.java")
        val crops = if (modCrops.isFile) {
            Regex("""new\s+CropData\(\s*"([^"]+)"\s*,\s*"([^"]+)"""")
                    .findAll(modCrops.readText(Charsets.UTF_8))
                    .map { it.groupValues[1] to it.groupValues[2] }.toList()
        } else emptyList()
        if (crops.isNotEmpty()) {
            crops.forEach { (crop, seed) ->
                val trade = mapOf(
                        "wants" to mapOf("id" to "minecraft:emerald", "count" to 2),
                        "gives" to mapOf("id" to "rice_to_meet_you:$seed"),
                        "max_uses" to 12,
                        "xp" to 1,
                        "reputation_discount" to 0.0)
                val dest = File(washoku26DataOut, "data/rice_to_meet_you/villager_trade/seed_$crop.json")
                dest.parentFile.mkdirs()
                dest.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(trade)) + "\n", Charsets.UTF_8)
            }
            val tag = mapOf("values" to crops.map { "rice_to_meet_you:seed_${it.first}" })
            val dest = File(washoku26DataOut, "data/minecraft/tags/villager_trade/wandering_trader/common.json")
            dest.parentFile.mkdirs()
            dest.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(tag)) + "\n", Charsets.UTF_8)
        }
        logger.lifecycle("generate26Data: $spawnFiles spawner + $stateFiles worldgen JSON + $patchFiles patch + $recipeFiles recipe + ${crops.size} seed trades -> ${washoku26DataOut}")
    }
}
