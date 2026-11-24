// 26.x 用のアイテムモデル定義を、共有 resources の models/item/*.json からビルド時に作る。
// まだどのノードからも呼ばない (P9-2 / P9-3 が processResources から呼ぶ)。
// 呼び出し: apply(from = rootProject.file("gradle/resources-26.gradle.kts"))
// 入力: washoku.resources.src (既定 common/src/main/resources)
// 出力: washoku.resources.26.out (既定 build/generated-resources-26)

val washoku26Src: File = (project.findProperty("washoku.resources.src") as? String)
    ?.let { rootProject.file(it) }
    ?: rootProject.file("common/src/main/resources")
val washoku26Out: File = (project.findProperty("washoku.resources.26.out") as? String)
    ?.let { rootProject.file(it) }
    ?: layout.buildDirectory.dir("generated-resources-26").get().asFile

val washoku26ItemModel = Regex("^assets/([^/]+)/models/item(/.*)$")

val generate26Items = tasks.register("generate26Items") {
    group = "washoku resources"
    description = "Generate 26.x items/*.json from the shared models/item/*.json."
    inputs.dir(washoku26Src)
    outputs.dir(washoku26Out)

    doLast {
        washoku26Out.mkdirs()
        var copied = 0
        washoku26Src.walkTopDown().filter { it.isFile }.forEach { file ->
            val rel = file.relativeTo(washoku26Src).path.replace('\\', '/')
            val match = washoku26ItemModel.matchEntire(rel)
            if (match != null) {
                val outRel = "assets/${match.groupValues[1]}/items${match.groupValues[2]}"
                val dest = File(washoku26Out, outRel)
                dest.parentFile.mkdirs()
                file.copyTo(dest, overwrite = true)
                copied++
            }
        }
        logger.lifecycle("generate26Items: $copied files -> ${washoku26Out}")
    }
}
