plugins {
    id("dev.kikugie.stonecutter")
}

// 生テキストを 1.21.1 の正しい形にするための指定。ビルド対象を絞る設定ではない
// （ビルド対象は Gradle タスクの :neoforge:1.21.1:build で選ぶ）。
stonecutter active "1.21.1"
