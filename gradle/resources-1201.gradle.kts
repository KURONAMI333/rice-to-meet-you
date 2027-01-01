import groovy.json.JsonOutput
import groovy.json.JsonSlurper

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

// 1.20.1 は複数形、共有側は 1.21+ の単数形。ここでパスだけ置き換える。
// worldgen / loot_modifiers / neoforge / tags/worldgen は 1.20.1 でも形が変わらないので対象外。
val washoku1201Plural = linkedMapOf(
    "recipe" to "recipes",
    "structure" to "structures",
    "loot_table" to "loot_tables",
    "advancement" to "advancements",
    "predicate" to "predicates",
    "tags/item" to "tags/items",
    "tags/block" to "tags/blocks",
    "tags/fluid" to "tags/fluids",
    "tags/entity_type" to "tags/entity_types",
    "tags/game_event" to "tags/game_events"
)

// data/<ns>/neoforge/** は 1.20.1 では data/<ns>/forge/**。
// 名前空間が neoforge の data/neoforge/** は data/forge/** へ移す。
val washoku1201NeoforgeNamespace = Regex("^data/([^/]+)/neoforge/(.*)$")
val washoku1201GlobalLoot = "data/neoforge/loot_modifiers/global_loot_modifiers.json"

// レシピの ItemStack は 1.20.1 の ItemStack.CODEC（id / Count / tag）に合わせる。
// components は 1.21 のデータコンポーネントで 1.20.1 の NBT と意味が違うため機械変換しない。
fun washoku1201ConvertRecipe(json: MutableMap<String, Any?>, where: String) {
    fun stack(key: String): MutableMap<String, Any?>? {
        @Suppress("UNCHECKED_CAST")
        return json[key] as? MutableMap<String, Any?>
    }

    fun convertOwn(stack: MutableMap<String, Any?>, key: String) {
        if (stack.containsKey("components")) {
            throw GradleException("$where: $key に components がある。1.20.1 の NBT へは機械変換できない。")
        }
        val count = stack.remove("count")
        if (count != null) stack["Count"] = count
    }

    fun convertVanilla(stack: MutableMap<String, Any?>) {
        if (stack.containsKey("components")) {
            throw GradleException("$where: result に components がある。1.20.1 の NBT へは機械変換できない。")
        }
        val id = stack.remove("id")
        if (id != null) stack["item"] = id
    }

    val type = json["type"] as? String ?: ""
    // dyed_wool_furniture はバニラの定形レシピ（ShapedRecipe）を継ぎ、1.20.1 では
    // ShapedRecipe.Serializer#fromJson がそのまま読む。result は vanilla 型の {item, count} へ変換する。
    // 自前 codec の {id, Count} へ変換すると、バニラの itemStackFromJson が item を見つけられず読込に失敗する。
    if (type.startsWith("rice_to_meet_you:") && type != "rice_to_meet_you:dyed_wool_furniture") {
        // 自前 codec は 1.20.1 では ItemStack.CODEC をそのまま使う。
        listOf("result", "byproduct", "poor_result").forEach { key ->
            stack(key)?.let { convertOwn(it, key) }
        }
    } else {
        // vanilla 型は result が {"item": ..., "count": N}。
        // Create 1.20.1 の粉砕等は results[].item を読む（create-1.20.1-6.0.8.jar の
        // data/create/recipes/milling/*.json で実物確認済み）。1.21+ の id のまま残すと読込に失敗する。
        when (val result = json["result"]) {
            is MutableMap<*, *> -> {
                @Suppress("UNCHECKED_CAST")
                convertVanilla(result as MutableMap<String, Any?>)
            }
            is List<*> -> result.forEach { entry ->
                @Suppress("UNCHECKED_CAST")
                (entry as? MutableMap<String, Any?>)?.let { convertVanilla(it) }
            }
        }
        (json["results"] as? List<*>)?.forEach { entry ->
            @Suppress("UNCHECKED_CAST")
            (entry as? MutableMap<String, Any?>)?.let { convertVanilla(it) }
        }
        if (type.startsWith("create:") && json.containsKey("heat_requirement")) {
            json["heatRequirement"] = json.remove("heat_requirement")
        }
    }
}

// 進捗の 1.21+ 形から 1.20.1 形へ: display.icon の id->item、
// タグ述語 {"items":"#tag"} -> {"tag":"tag"}（recipe_unlocked 条件は両版とも "recipe" で共通）。
fun washoku1201ConvertAdvancement(node: Any?) {
    when (node) {
        is MutableMap<*, *> -> {
            @Suppress("UNCHECKED_CAST")
            val map = node as MutableMap<String, Any?>
            val display = map["display"] as? MutableMap<String, Any?>
            @Suppress("UNCHECKED_CAST")
            val icon = display?.get("icon") as? MutableMap<String, Any?>
            if (icon != null && icon.containsKey("id")) {
                icon["item"] = icon.remove("id")
                icon.remove("count")
            }

            val items = map["items"]
            if (items is String && items.startsWith("#") && map.size == 1) {
                map.remove("items")
                map["tag"] = items.substring(1)
            }
            map.values.forEach { washoku1201ConvertAdvancement(it) }
        }
        is MutableList<*> -> node.forEach { washoku1201ConvertAdvancement(it) }
    }
}

// 1.20.1 の configured_feature は IntProvider の引数を value の下に包む (1.21+ は同じ階層に並べる)。
// 例: 1.21 {"type":"minecraft:uniform","min_inclusive":1,"max_inclusive":2}
//     1.20 {"type":"minecraft:uniform","value":{"min_inclusive":1,"max_inclusive":2}}
// 1.20.1 の jar (data/minecraft/worldgen/configured_feature) で包む形を確認できた型だけ変換する。
// clamped_normal は min/max に名前が変わり、trapezoid は configured_feature に実例が無いので、
// 出てきた時は黙って 1.21 の形を書かずに止める。
val washoku1201IntProviderWrapped = setOf("uniform", "biased_to_bottom", "clamped")
val washoku1201IntProviderUnsupported = setOf("clamped_normal", "trapezoid")
val washoku1201ConfiguredFeature = Regex("^data/[^/]+/worldgen/configured_feature/.+\\.json$")

fun washoku1201WrapIntProviders(node: Any?, where: String): Boolean {
    var changed = false
    when (node) {
        is MutableMap<*, *> -> {
            @Suppress("UNCHECKED_CAST")
            val map = node as MutableMap<String, Any?>
            val type = map["type"] as? String
            if (type != null && type.startsWith("minecraft:") && !map.containsKey("value")) {
                val name = type.removePrefix("minecraft:")
                if (name in washoku1201IntProviderUnsupported) {
                    throw GradleException("$where: $type は 1.20.1 の形が 1.21+ と違う。機械変換できない。")
                }
                if (name in washoku1201IntProviderWrapped) {
                    val inner = linkedMapOf<String, Any?>()
                    map.keys.toList().forEach { key -> if (key != "type") inner[key] = map.remove(key) }
                    map["value"] = inner
                    changed = true
                }
            }
            map.values.forEach { child ->
                if (washoku1201WrapIntProviders(child, where)) changed = true
            }
        }
        is MutableList<*> -> node.forEach { child ->
            if (washoku1201WrapIntProviders(child, where)) changed = true
        }
    }
    return changed
}

// Tier 2 の条件付きレシピは共有側に neoforge:conditions と fabric:load_conditions を併記する。
// 1.20.1 ではこのスクリプトを適用するプロジェクトで形を切り替える:
// Fabric は fabric:load_conditions のまま、Forge は裸の "conditions" (forge:mod_loaded) へ写す。
// Forge 1.20.1 の RecipeManager はキー "conditions" で条件を読む（forge:conditions ではない。
// Forge 1.20.1-47.2.30 の RecipeManager.java processConditions(…, "conditions", …) と
// Croptopia Forge 1.20.1 jar の実物で確認済み）。
// 他ローダーのキーを残すと未知の条件として読まれるため、使わないキーは落とす。
val washoku1201IsFabric: Boolean = project.path.contains(":fabric:")

fun washoku1201ConvertConditions(json: MutableMap<String, Any?>, where: String) {
    @Suppress("UNCHECKED_CAST")
    val neoforgeConds = json.remove("neoforge:conditions") as? List<Any?>
    @Suppress("UNCHECKED_CAST")
    val fabricConds = json["fabric:load_conditions"] as? List<Any?>
    // 知っている条件型（neoforge:mod_loaded / fabric:all_mods_loaded / forge:mod_loaded）以外は、
    // 黙って落とさずビルドを止める（条件を取りこぼすと相手MODなしでもレシピが有効化されてしまう）。
    neoforgeConds?.forEach { entry ->
        val map = entry as? Map<*, *>
            ?: throw GradleException("$where: neoforge:conditions の要素がオブジェクトでない: $entry")
        if (map["type"] != "neoforge:mod_loaded" || map["modid"] !is String) {
            throw GradleException("$where: 未知の neoforge condition type: ${map["type"]} (modid=${map["modid"]})")
        }
    }
    fabricConds?.forEach { entry ->
        val map = entry as? Map<*, *>
            ?: throw GradleException("$where: fabric:load_conditions の要素がオブジェクトでない: $entry")
        if (map["condition"] != "fabric:all_mods_loaded" || map["values"] !is List<*>) {
            throw GradleException("$where: 未知の fabric load condition: ${map["condition"]} (values=${map["values"]})")
        }
    }
    @Suppress("UNCHECKED_CAST")
    (json["conditions"] as? List<Any?>)?.forEach { entry ->
        val map = entry as? Map<*, *>
            ?: throw GradleException("$where: conditions の要素がオブジェクトでない: $entry")
        if (map["type"] != "forge:mod_loaded") {
            throw GradleException("$where: 未知の condition type: ${map["type"]}")
        }
    }
    if (washoku1201IsFabric) {
        return
    }
    json.remove("fabric:load_conditions")
    if (neoforgeConds == null && fabricConds == null) {
        return
    }
    val modids = mutableListOf<String>()
    neoforgeConds?.forEach { entry ->
        (entry as? Map<*, *>)?.get("modid")?.toString()?.let { modids.add(it) }
    }
    if (modids.isEmpty()) {
        fabricConds?.forEach { entry ->
            ((entry as? Map<*, *>)?.get("values") as? List<*>)?.forEach { modids.add(it.toString()) }
        }
    }
    json["conditions"] = modids.map { linkedMapOf<String, Any?>("type" to "forge:mod_loaded", "modid" to it) }
}

// c: タグのパスから 1.20.1 Forge の forge: 名前空間のパスへの写像。
// FarmersDelight-1.20.1-1.3.4.jar の data/forge/tags/items/ 実物
// （raw_pork / raw_chicken / raw_beef / raw_mutton / raw_meat /
// raw_fishes{,/cod,/salmon} / vegetables）と Croptopia 1.20.1 の forge:tuna で確認済み。
fun washoku1201ForgeTwinPath(path: String): String = when (path) {
    "tools/knife" -> "tools/knives"
    "foods/raw_pork" -> "raw_pork"
    "foods/raw_chicken" -> "raw_chicken"
    "foods/raw_beef" -> "raw_beef"
    "foods/raw_mutton" -> "raw_mutton"
    "foods/raw_meat" -> "raw_meat"
    "foods/raw_salmon" -> "raw_fishes/salmon"
    "foods/raw_cod" -> "raw_fishes/cod"
    "foods/raw_fish" -> "raw_fishes"
    "foods/raw_tuna" -> "tuna"
    "foods/vegetable" -> "vegetables"
    "foods/cooked_rice" -> "cooked_rice"
    "foods/miso" -> "miso"
    "foods/soy_sauce" -> "soy_sauce"
    else -> if (path.startsWith("foods/vegetables/")) {
        "vegetables/" + path.removePrefix("foods/vegetables/")
    } else {
        path
    }
}

val generate1201Resources = tasks.register("generate1201Resources") {
    group = "washoku resources"
    description = "Generate 1.20.1 plural-form data resources from the shared singular-form resources."
    inputs.dir(washoku1201Src)
    outputs.dir(washoku1201Out)

    doLast {
        washoku1201Out.deleteRecursively()
        washoku1201Out.mkdirs()
        var written = 0

        fun tagEntryId(entry: Any?): String? = when (entry) {
            is String -> entry
            is Map<*, *> -> entry["id"] as? String
            else -> null
        }

        fun dedupeTagValues(entries: List<Any?>): MutableList<Any?> {
            val result = mutableListOf<Any?>()
            val indexById = linkedMapOf<String, Int>()
            entries.forEach { entry ->
                val id = tagEntryId(entry)
                if (id == null) {
                    result.add(entry)
                    return@forEach
                }
                val existingIdx = indexById[id]
                if (existingIdx == null) {
                    indexById[id] = result.size
                    result.add(entry)
                } else if (entry is String && result[existingIdx] is Map<*, *>) {
                    // 必須指定（プレーン文字列）があれば optional 指定より優先する。
                    result[existingIdx] = entry
                }
            }
            return result
        }

        washoku1201Src.walkTopDown().filter { it.isFile }.forEach { file ->
            val rel = file.relativeTo(washoku1201Src).path.replace('\\', '/')

            // Botany Pots 1.20.1 は botanypots:crop 形式で、botanypots:block_derived_crop は存在しない
            // （BotanyPots-Forge-1.20.1-13.0.43.jar の data/botanypots/recipes/minecraft/crop/*.json で実物確認済み）。
            // 共有側の block_derived_crop は block と seed の input しか持たず、1.20.1 の
            // categories / growthTicks / display / drops を機械変換では再現できないため、
            // 1.20.1 出力からは data/botanypots/ を除外する（processResources 側の
            // data/*/recipe/** 除外と合わせて、1.20.1 の形では一切出さない）。
            if (rel.startsWith("data/botanypots/")) return@forEach
            if (rel.startsWith("data/rice_to_meet_you/jukebox_song/")) return@forEach

            val outRel = when {
                rel == washoku1201GlobalLoot -> "data/forge/loot_modifiers/global_loot_modifiers.json"
                washoku1201NeoforgeNamespace.matches(rel) -> {
                    val m = washoku1201NeoforgeNamespace.find(rel)!!
                    "data/${m.groupValues[1]}/forge/${m.groupValues[2]}"
                }
                else -> {
                    var p = rel
                    washoku1201Plural.forEach { (from, to) ->
                        p = p.replace(Regex("(^|/)${Regex.escape(from)}(/|$)")) {
                            "${it.groupValues[1]}${to}${it.groupValues[2]}"
                        }
                    }
                    p
                }
            }

            val isConfiguredFeature = washoku1201ConfiguredFeature.matches(rel)
            // 形も中身も変わらないものは共有 resources のまま使う（processResources が拾う）。
            if (outRel == rel && !isConfiguredFeature) return@forEach

            val text = file.readText()
            val outText = when {
                rel == washoku1201GlobalLoot -> {
                    @Suppress("UNCHECKED_CAST")
                    val json = JsonSlurper().parseText(text) as MutableMap<String, Any?>
                    json.putIfAbsent("replace", false)
                    JsonOutput.prettyPrint(JsonOutput.toJson(json)) + "\n"
                }
                washoku1201NeoforgeNamespace.matches(rel) -> text
                    .replace("\"neoforge:", "\"forge:")
                    .replace("\"#c:is_", "\"#rice_to_meet_you:is_")
                outRel.contains("/tags/") && outRel.endsWith(".json") -> {
                    // c: の慣習タグは 1.20.1 Forge が供給しないので、無くても error ログを出さない形にする。
                    // 1.20.1 Forge の MOD (Croptopia 等) は forge: 名前空間で同じタグを持つため、
                    // #c: 参照ごとに #forge: の双子参照 (required:false) を並べる。Fabric 側は forge: を読まないので無害。
                    // 包丁だけは 1.20.1 側の名前が複数形 (forge:tools/knives) なので写像する。
                    fun forgeTwin(cTag: String): String {
                        val path = cTag.removePrefix("#c:")
                        return "#forge:${washoku1201ForgeTwinPath(path)}"
                    }
                    @Suppress("UNCHECKED_CAST")
                    val json = JsonSlurper().parseText(text) as MutableMap<String, Any?>
                    val values = json["values"] as? List<*> ?: emptyList<Any?>()
                    val mapped = mutableListOf<Any?>()
                    values.forEach { entry ->
                        when {
                            entry is String && entry.startsWith("#c:") -> {
                                mapped.add(linkedMapOf("id" to entry, "required" to false))
                                mapped.add(linkedMapOf("id" to forgeTwin(entry), "required" to false))
                            }
                            entry is Map<*, *> -> {
                                @Suppress("UNCHECKED_CAST")
                                val obj = entry as Map<String, Any?>
                                val id = obj["id"] as? String
                                mapped.add(entry)
                                if (id != null && id.startsWith("#c:")) {
                                    mapped.add(linkedMapOf("id" to forgeTwin(id), "required" to false))
                                }
                            }
                            else -> mapped.add(entry)
                        }
                    }
                    // コード側の COMMON_RAW_FISH は c:foods/raw_fish を読む。1.20.1 Forge では
                    // 他MODの魚は forge:raw_fishes 側にあるため、required:false で双子を足して拾う。
                    if (rel == "data/c/tags/item/foods/raw_fish.json"
                        && mapped.none { tagEntryId(it) == "#forge:raw_fishes" }) {
                        mapped.add(linkedMapOf("id" to "#forge:raw_fishes", "required" to false))
                    }
                    json["values"] = dedupeTagValues(mapped)
                    JsonOutput.prettyPrint(JsonOutput.toJson(json)) + "\n"
                }
                outRel.contains("/advancements/") -> {
                    @Suppress("UNCHECKED_CAST")
                    val json = JsonSlurper().parseText(text) as MutableMap<String, Any?>
                    washoku1201ConvertAdvancement(json)
                    JsonOutput.prettyPrint(JsonOutput.toJson(json)) + "\n"
                }
                outRel.contains("/recipes/") -> {
                    @Suppress("UNCHECKED_CAST")
                    val json = JsonSlurper().parseText(text) as MutableMap<String, Any?>
                    washoku1201ConvertRecipe(json, rel)
                    washoku1201ConvertConditions(json, rel)
                    JsonOutput.prettyPrint(JsonOutput.toJson(json)) + "\n"
                }
                isConfiguredFeature -> {
                    @Suppress("UNCHECKED_CAST")
                    val json = JsonSlurper().parseText(text) as MutableMap<String, Any?>
                    if (!washoku1201WrapIntProviders(json, rel)) return@forEach
                    JsonOutput.prettyPrint(JsonOutput.toJson(json)) + "\n"
                }
                else -> text
            }

            // Create 1.20.1 の生成物に results[].id や heat_requirement が残ったらビルドを止める（回帰防止）。
            if (rel.startsWith("data/create/") && outRel.contains("/recipes/")) {
                if (outText.contains("\"id\"")) {
                    throw GradleException("$rel: 1.20.1 生成物の $outRel に \"id\" が残っている。Create 1.20.1 は results[].item を読む。")
                }
                if (outText.contains("\"heat_requirement\"")) {
                    throw GradleException("$rel: 1.20.1 生成物の $outRel に \"heat_requirement\" が残っている。Create 0.5 は heatRequirement を読む。")
                }
            }
            val dest = File(washoku1201Out, outRel)
            dest.parentFile.mkdirs()
            dest.writeText(outText)
            written++
            // 自前で提供する c: アイテムタグは forge: 名前空間にも複写する。
            // 1.20.1 Forge の MOD は forge:tags/items 側しか見ないため (Croptopia 1.20.1 の実測)。
            // 包丁は forge:tools/knives (複数形) へ写す。
            // 注意: c: 側の変換で追加された #forge:<rest> をそのまま複写すると自己循環タグになり
            // Forge 1.20.1 の DependencySorter.isCyclic が StackOverflowError で落ちるため、
            // 自己参照 (#forge:<rest>) と c: 側への相互参照 (#c:<orig>) を必ず除外して書き出す。
            if (rel.startsWith("data/c/tags/item/") && rel.endsWith(".json")) {
                val origPath = rel.removePrefix("data/c/tags/item/").removeSuffix(".json")
                val rest = washoku1201ForgeTwinPath(origPath)
                val selfForgeTag = "#forge:$rest"
                val twinCTag = "#c:$origPath"
                @Suppress("UNCHECKED_CAST")
                val forgeJson = JsonSlurper().parseText(outText) as MutableMap<String, Any?>
                val forgeDest = File(washoku1201Out, "data/forge/tags/items/$rest.json")
                val combined = mutableListOf<Any?>()
                if (forgeDest.exists()) {
                    @Suppress("UNCHECKED_CAST")
                    val existingJson = JsonSlurper().parseText(forgeDest.readText()) as? Map<String, Any?>
                    val existingValues = existingJson?.get("values") as? List<*> ?: emptyList<Any?>()
                    combined.addAll(existingValues)
                }
                combined.addAll(forgeJson["values"] as? List<*> ?: emptyList<Any?>())
                val forgeValues = dedupeTagValues(combined.filter { entry ->
                    val id = tagEntryId(entry)
                    id != selfForgeTag && id != twinCTag
                })
                forgeJson["values"] = forgeValues
                val forgeOutText = JsonOutput.prettyPrint(JsonOutput.toJson(forgeJson)) + "\n"
                forgeDest.parentFile.mkdirs()
                forgeDest.writeText(forgeOutText)
                written++
                // 1.20.1 バニラは minecraft:tags/items/music_discs を持つ（1.21+ では廃止）。
                if (origPath == "music_discs") {
                    val vanillaDest = File(washoku1201Out, "data/minecraft/tags/items/music_discs.json")
                    vanillaDest.parentFile.mkdirs()
                    vanillaDest.writeText(forgeOutText)
                    written++
                }
            }
        }
        logger.lifecycle("generate1201Resources: $written files -> ${washoku1201Out}")
    }
}

// processResources は共有 resources を先に取り込み、生成物を後から重ねる (duplicatesStrategy = EXCLUDE)。
// そのため configured_feature のように「同じパスで中身だけ変える」ものは共有側の 1.21+ の形が残る。
// 変換が必要なファイルだけ、コピー後の出力先で置き換える (JAR に 1.21+ の形を入れない)。
tasks.withType<ProcessResources>().configureEach {
    // 1.20.1 には jukebox_song データレジストリが存在しないため JAR へ入れない。
    exclude("data/rice_to_meet_you/jukebox_song/**")
    val copyTask: ProcessResources = this
    doLast {
        val destRoot = copyTask.destinationDir
        var rewritten = 0
        washoku1201Src.walkTopDown().filter { it.isFile }.forEach { file ->
            val rel = file.relativeTo(washoku1201Src).path.replace('\\', '/')
            if (!washoku1201ConfiguredFeature.matches(rel)) return@forEach
            @Suppress("UNCHECKED_CAST")
            val json = JsonSlurper().parseText(file.readText()) as MutableMap<String, Any?>
            if (!washoku1201WrapIntProviders(json, rel)) return@forEach
            val dest = File(destRoot, rel)
            dest.parentFile.mkdirs()
            dest.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(json)) + "\n")
            rewritten++
        }
        if (rewritten > 0) {
            logger.lifecycle("generate1201Resources: $rewritten configured_feature files rewritten in $destRoot")
        }
    }
}
