# 変更履歴

## [Unreleased]

- CONTRIBUTINGを日本語正本化し（日本語 `CONTRIBUTING.md`／英語 `CONTRIBUTING.en.md`）、言語切替リンクを更新した。

- ドキュメント構成を最適化: 日本語READMEを正本（`README.md`）とし、英語版を `README.en.md` へ移した（言語切替リンクと参照を更新）。

- 依存関係の不安定化を防ぐ機構をそろえた（Dependabot週次・minor/patchグループ化・major分離、更新・戻し手順の文書化。ライブラリ依存は無くツールチェーンは版固定済み）

- イシュー・プルリクエスト運用を全リポジトリ共通の形へ統一した（小さい話題ごとにイシューを一つ作成し、節目ごとにメモコメントを残す。イシューテンプレート3種、PRテンプレート、ラベル体系、CONTRIBUTINGの明記）。

- 署名: 正式な配布署名鍵を生成し、Releaseワークフローは鍵シークレット未登録なら失敗する形にした。同梱していた `debug.keystore` をHEADから外し（履歴には残る）、今後はgit管理外のローカル生成に変更。正式鍵版はデバッグ署名の旧版から上書き更新できない

- 文書: READMEを英日二本立て化（README.md=英語、README.ja.md=日本語、冒頭に言語切替リンク）。ライセンス節を追加
- CIがmainへのpushでもキャンセルされていた問題を修正（キャンセルはPRのみ）。文書のみの変更でもCIを実行し、版の検証はAndroidManifestから導出するよう変更
- 秘密情報スキャン（検出値は表示せず場所と種別のみ）とテスト0件ガードをCI・Releaseへ追加。Releaseにtimeout・同時実行の直列化・成果物欠落時のエラー化・APK版一致検証を追加
- Dependabot（GitHub Actions）を追加し、actions/checkoutをv7へ更新。JAVA_HOMEの既定パスが無い環境では共有JDK・PATH上のjavaへ退避するよう修正

## v1.0.0 (2026-12-05)

- 初版。YouTuber情報アプリ「ようつべ」を新規作成
- 内蔵データ 16 チャンネル（メイン6、ゆっくり実況発掘5、VTuber発掘5）
- 一覧（検索、ジャンル絞り込み: ゆっくり実況 / VTuber / 切り抜き / 実況、お気に入りのみ）
- 詳細画面（ジャンル、特徴メモ、収録プレイリスト本数、YouTubeプレイリストへの外部リンク）
- お気に入りを SharedPreferences に端末内保存
- Gradle を使わない手動ビルド（aapt2 → kotlinc → R8/D8 → zipalign → apksigner）、ワンコマンド `build.sh` / `build.bat`
- 純ロジック単体テストと軽量 CI（テスト + APK ビルド、Markdown のみの変更はスキップ）
