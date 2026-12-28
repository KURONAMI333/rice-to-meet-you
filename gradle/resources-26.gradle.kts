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
val washoku26SpawnEggs = setOf("wagyu_spawn_egg", "tuna_spawn_egg", "bonito_spawn_egg", "mackerel_spawn_egg", "yellowtail_spawn_egg", "sea_bream_spawn_egg", "eel_spawn_egg", "octopus_spawn_egg", "shrimp_spawn_egg")
val washoku26EggSrc: File = rootProject.file("common/src/main/resources-26.3/assets")
// 羊毛で作る染め直せる家具。26.x のアイテム定義は minecraft:dye の tint で、アイテムの染色成分
// （FurnitureColors#setColor が既定色以外の時だけ DYED_COLOR へ刻む）を読む。既定色は成分が無い時の色。
// 値は DyeColor の textureDiffuseColor（WHITE=0xF9FFFE / RED=0xB02E26）に不透明の α を足した ARGB。
val washoku26DyedFurniture = mapOf(
    "nodate_gasa" to (0xFF000000L or 0xB02E26L).toInt(),
    "zabuton" to (0xFF000000L or 0xB02E26L).toInt(),
    "noren_plain" to (0xFF000000L or 0xF9FFFEL).toInt(),
    "yatai" to (0xFF000000L or 0xB02E26L).toInt(),
    "ramen_counter" to (0xFF000000L or 0xB02E26L).toInt(),
    "red_lantern" to (0xFF000000L or 0xB02E26L).toInt(),
    "endai" to (0xFF000000L or 0xB02E26L).toInt()
)

// Tier 2 の条件付きレシピは相手MODの 26.3 版が無いため 26.3 の jar へ入れない。
// generate26Data で生成しないだけでは共有 resources がそのままコピーされてしまうので、
// ProcessResources 側でも除外する (generate26Data の条件判定と二重に守る)。
tasks.withType<ProcessResources>().configureEach {
    exclude("data/create/recipe/milling/rice_to_meet_you_*.json")
    exclude("data/botanypots/recipe/rice_to_meet_you/**")
    exclude("data/rice_to_meet_you/recipe/prep_table/udon_noodles_from_farm_and_charm_dough.json")
    // 26.3 のスポーンエッグは generate26Items が専用モデル＋PNGを生成する（共有の template_spawn_egg 形は入れない）。
    exclude("assets/rice_to_meet_you/models/item/washoku_spawn_egg_template.json")
    val resourcesTask = this
    doLast {
        // DuplicatesStrategy.EXCLUDE では from() の順序で共有モデルが勝つローダーが混ざるため、
        // 生成したスポーンエッグ専用モデルで出力先を上書きする。
        val destDir = resourcesTask.outputs.files.singleFile
        washoku26SpawnEggs.forEach { id ->
            val generated = File(washoku26Out, "assets/rice_to_meet_you/models/item/$id.json")
            if (generated.isFile) {
                val dest = File(destDir, "assets/rice_to_meet_you/models/item/$id.json")
                dest.parentFile.mkdirs()
                generated.copyTo(dest, overwrite = true)
            }
        }
    }
}

val generate26Items = tasks.register("generate26Items") {
    group = "washoku resources"
    description = "Generate 26.x item definitions from the shared models/item/*.json."
    inputs.dir(washoku26Src)
    inputs.dir(washoku26EggSrc)
    outputs.dir(washoku26Out)

    doLast {
        washoku26Out.deleteRecursively()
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
            val modelNode = if (overrides != null) {
                @Suppress("UNCHECKED_CAST")
                val keys = (overrides.first()["predicate"] as Map<String, Any>).keys.toList()
                orderDispatch(overrides, keys, model)
            } else {
                washoku26DyedFurniture[id]?.let { default ->
                    // 家具モデルの tintindex 0（布）を、染色成分（無ければ既定色）で染める。
                    mapOf(
                        "type" to "minecraft:model",
                        "model" to model,
                        "tints" to listOf(mapOf("type" to "minecraft:dye", "default" to default))
                    )
                } ?: mapOf("type" to "minecraft:model", "model" to model)
            }
            if (id in washoku26SpawnEggs) {
                // 26.3 は描き下ろしPNGの専用スポーンエッグ。tint無しの generated モデルにする
                // （定義側 modelNode は既定の tint 無し minecraft:model -> $ns:item/$id のまま）。
                val eggModel = File(washoku26Out, "assets/$ns/models/item/$id.json")
                eggModel.parentFile.mkdirs()
                eggModel.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(mapOf(
                        "parent" to "minecraft:item/generated",
                        "textures" to mapOf("layer0" to "$ns:item/$id")))) + "\n", Charsets.UTF_8)
                val eggTexture = File(washoku26EggSrc, "$ns/textures/item/$id.png")
                val eggDest = File(washoku26Out, "assets/$ns/textures/item/$id.png")
                eggDest.parentFile.mkdirs()
                eggTexture.copyTo(eggDest, overwrite = true)
            }
            val definition = mapOf("model" to modelNode)
            val dest = File(washoku26Out, "assets/$ns/items/$id.json")
            dest.parentFile.mkdirs()
            dest.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(definition)) + "\n", Charsets.UTF_8)
            definitions++
        }
        // GeckoLib 5.x は geo/ と animations/ を geckolib/models/ と geckolib/animations/ で読む。
        // 共有側に未配置でもエラーにしない。
        var geckoFiles = 0
        val geoDir = File(washoku26Src, "assets/rice_to_meet_you/geo")
        if (geoDir.isDirectory) {
            geoDir.walkTopDown().filter { it.isFile }.forEach { file ->
                val rel = file.relativeTo(geoDir).path.replace('\\', '/')
                val dest = File(washoku26Out, "assets/rice_to_meet_you/geckolib/models/$rel")
                dest.parentFile.mkdirs()
                file.copyTo(dest, overwrite = true)
                geckoFiles++
            }
        }
        val animationsDir = File(washoku26Src, "assets/rice_to_meet_you/animations")
        if (animationsDir.isDirectory) {
            animationsDir.walkTopDown().filter { it.isFile }.forEach { file ->
                val rel = file.relativeTo(animationsDir).path.replace('\\', '/')
                val dest = File(washoku26Out, "assets/rice_to_meet_you/geckolib/animations/$rel")
                dest.parentFile.mkdirs()
                file.copyTo(dest, overwrite = true)
                geckoFiles++
            }
        }
        logger.lifecycle("generate26Items: $definitions definitions ($blockModels block models, $geckoFiles geckolib assets) -> ${washoku26Out}")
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
                    .replace("\"minecraft:weighted_state_provider\"", "\"minecraft:weighted\"")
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
                        .replace("\"minecraft:simple_state_provider\"", "\"minecraft:simple\"")
                        .replace("\"minecraft:weighted_state_provider\"", "\"minecraft:weighted\"")) as Map<String, Any>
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
        // 26.x villager trades (Washoku Chef Lv1-5 + append-only Farmer/Fisherman/Butcher)
        val tradesFile = rootProject.file("common/src/main/java/com/kuronami/ricetomeetyou/village/WashokuVillagerTrades.java")
        var villagerTradeFiles = 0
        if (tradesFile.isFile) {
            val specRegex = Regex(
                    """spec\(\s*"([^"]+)"\s*,\s*(\d+)\s*,\s*"([^"]+)"\s*,\s*"([^"]+)"\s*,\s*(\d+)\s*,\s*"([^"]+)"\s*,\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*,\s*([0-9.]+)F?\s*\)""")
            val byProfLevel = linkedMapOf<Pair<String, Int>, MutableList<String>>()
            specRegex.findAll(tradesFile.readText(Charsets.UTF_8)).forEach { m ->
                val prof = m.groupValues[1]
                val level = m.groupValues[2].toInt()
                val key = m.groupValues[3]
                val wantId = m.groupValues[4]
                val wantCount = m.groupValues[5].toInt()
                val giveId = m.groupValues[6]
                val giveCount = m.groupValues[7].toInt()
                val maxUses = m.groupValues[8].toInt()
                val xp = m.groupValues[9].toInt()
                val mult = m.groupValues[10].toDouble()

                val wants = linkedMapOf<String, Any>("id" to wantId)
                if (wantCount > 1) wants["count"] = wantCount
                val gives = linkedMapOf<String, Any>("id" to giveId)
                if (giveCount > 1) gives["count"] = giveCount
                val trade = linkedMapOf<String, Any>(
                        "gives" to gives,
                        "max_uses" to maxUses,
                        "reputation_discount" to mult,
                        "wants" to wants,
                        "xp" to xp)
                val tradePath = "$prof/$level/$key"
                val tradeDest = File(washoku26DataOut, "data/rice_to_meet_you/villager_trade/$tradePath.json")
                tradeDest.parentFile.mkdirs()
                tradeDest.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(trade)) + "\n", Charsets.UTF_8)
                byProfLevel.getOrPut(prof to level) { mutableListOf() }.add("rice_to_meet_you:$tradePath")
                villagerTradeFiles++
            }
            byProfLevel.forEach { (profLevel, ids) ->
                val (prof, level) = profLevel
                val tagNs = if (prof == "washoku_chef") "rice_to_meet_you" else "minecraft"
                val tagJson = linkedMapOf<String, Any>("replace" to false, "values" to ids)
                val tagDest = File(washoku26DataOut, "data/$tagNs/tags/villager_trade/$prof/level_$level.json")
                tagDest.parentFile.mkdirs()
                tagDest.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(tagJson)) + "\n", Charsets.UTF_8)
                if (prof == "washoku_chef") {
                    val setJson = linkedMapOf<String, Any>(
                            "amount" to 2,
                            "random_sequence" to "rice_to_meet_you:trade_set/$prof/level_$level",
                            "trades" to "#rice_to_meet_you:$prof/level_$level")
                    val setDest = File(washoku26DataOut, "data/rice_to_meet_you/trade_set/$prof/level_$level.json")
                    setDest.parentFile.mkdirs()
                    setDest.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(setJson)) + "\n", Charsets.UTF_8)
                }
            }
        }
        logger.lifecycle("generate26Data: $spawnFiles spawner + $stateFiles worldgen JSON + $patchFiles patch + $recipeFiles recipe + ${crops.size} seed trades + $villagerTradeFiles villager trades -> ${washoku26DataOut}")
    }
}
