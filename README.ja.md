# ようつべ

[English](README.md) | [日本語](README.ja.md)


| 項目 | 内容 |
| --- | --- |
| バージョン | v1.0.0 |
| 状態 | ✅ 初版完成（ビルド検証済み、実機確認は未実施） |
| パッケージ | `jp.mabu.youtsube` |
| 稼働先 | Android 端末（ローカルアプリ、minSdk 26 / targetSdk 34） |
| 実装 | Kotlin 2.0.21 + Android 標準 View（手動ビルド、Gradle 不使用） |

YouTuber情報をオフラインで見るためのアプリ。一般YouTuber（ゆっくり実況・ホラーゲーム実況中心）が対象で、VTuber専用の別アプリとは別物。ネットワーク通信は行わず、チャンネル情報はすべてアプリ内蔵データ、お気に入りは端末内に保存する。

## 機能

| 画面 | 機能 |
| --- | --- |
| 一覧 | 内蔵チャンネル一覧、名前・ハンドル・メモで検索、ジャンル絞り込み（ゆっくり実況 / VTuber / 切り抜き / 実況）、お気に入りのみ表示 |
| 詳細 | ジャンル、グループ、特徴メモ、収録プレイリスト本数、YouTubeプレイリストを開く外部リンク（Intent）、お気に入り登録／解除 |

## 内蔵データ

指示で列挙された 16 チャンネル（メイン6 + ゆっくり実況発掘5 + VTuber発掘5）を収録する。当初「17チャンネル」とされたが、列挙分は 16 であり、創作で水増しはしていない。

- メイン: ほらホラー（41本）、ホワイト（44本）、キヨ 切り抜き @kiyo_kirimoji（40本）、アスモ（43本）、あまみん／旧名 雨水（42本）、ziggle / Ziggru（41本）— 本数は個人別プレイリストの収録本数
- ゆっくり実況 発掘: asdfgame、ゆっくりクウカイと言う名の生命体、ふつうのくま、カモロコ、あまポン（共通プレイリスト `PLGgTnw4klxA0`）
- VTuber 発掘: chibidoki、一ノ瀬うるは、珠乃井ナナ、ズズちゃんねる、ローレン・イロアス（共通プレイリスト `PLCejRPUcdxaI`）

不確かな特徴は書かず、メモが無いチャンネルは詳細で「メモなし」と表示する。

## 設定と保存先

| 保存先 | キー | 内容 |
| --- | --- | --- |
| SharedPreferences `favorites` | `favorite_ids` | お気に入りチャンネルの ID 集合 |

## 権限

権限は一切要求しない。インターネット権限も付けていない（完全オフライン）。プレイリストは外部の YouTube アプリ／ブラウザで開く。

## ビルド

```bash
./build.sh              # 単体テスト → APK ビルド → 署名 → dist/youtsube.apk
./build.sh --skip-tests # テストを省略
```

Windows では `build.bat`（Git Bash / WSL 経由で `build.sh` を実行する）。

- ツールチェーン: JDK 21、Kotlin コンパイラ 2.0.21（`~/workspace/tools/kotlin` 等、`tools/kotlin-env.sh` が解決）、Android SDK（platform android-34 / build-tools 34.0.0）
- 依存ライブラリは無し（Android 標準 + Kotlin 標準ライブラリのみ）。単体 R8 8.7.18 の D8 で dex 化する（`tools/r8-8.7.18.jar`、リポジトリには含めず CI で取得）
- 署名: 既定は同梱の `debug.keystore`。自分の鍵で署名する場合は環境変数で指定する（値はファイルに書かない）

| 環境変数 | 内容 |
| --- | --- |
| `YOUTSUBE_KEYSTORE` / `RELEASE_KEYSTORE` | 鍵ストアのパス |
| `YOUTSUBE_KEYSTORE_PASS` / `RELEASE_KEYSTORE_PASS` | 鍵ストアのパスワード |
| `YOUTSUBE_KEY_ALIAS` / `RELEASE_KEY_ALIAS` | 鍵のエイリアス（既定 `androiddebugkey`） |
| `YOUTSUBE_KEY_PASS` / `RELEASE_KEY_PASS` | 鍵のパスワード（既定はストアと同じ） |

## 既知の制限

- 実機での動作確認は未実施（表示・お気に入り保存・外部リンク起動は端末依存）
- チャンネル情報は内蔵データのみで、アプリ内での追加・編集・自動更新はできない
- 既定の署名はデバッグ鍵のため、配布時は環境変数で自分の鍵を指定する

## ライセンス

[MIT License](LICENSE) です。
