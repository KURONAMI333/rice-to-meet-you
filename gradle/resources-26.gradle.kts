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
            val definition = mapOf("model" to mapOf("type" to "minecraft:model", "model" to model))
            val dest = File(washoku26Out, "assets/$ns/items/$id.json")
            dest.parentFile.mkdirs()
            dest.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(definition)) + "\n", Charsets.UTF_8)
            definitions++
        }
        logger.lifecycle("generate26Items: $definitions definitions ($blockModels block models) -> ${washoku26Out}")
    }
}
