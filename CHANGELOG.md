# 変更履歴

## v1.0.0 (2026-12-05)

- 初版。YouTuber情報アプリ「ようつべ」を新規作成
- 内蔵データ 16 チャンネル（メイン6、ゆっくり実況発掘5、VTuber発掘5）
- 一覧（検索、ジャンル絞り込み: ゆっくり実況 / VTuber / 切り抜き / 実況、お気に入りのみ）
- 詳細画面（ジャンル、特徴メモ、収録プレイリスト本数、YouTubeプレイリストへの外部リンク）
- お気に入りを SharedPreferences に端末内保存
- Gradle を使わない手動ビルド（aapt2 → kotlinc → R8/D8 → zipalign → apksigner）、ワンコマンド `build.sh` / `build.bat`
- 純ロジック単体テストと軽量 CI（テスト + APK ビルド、Markdown のみの変更はスキップ）
