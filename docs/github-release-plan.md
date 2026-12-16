# GitHub Releases でのAPK公開 準備メモ（くらしのストック）

作成日: 2026-12-16
方針（決定事項）: GitHub ReleasesでAPKを無料配布する。Google Playは当面行わない。公開するAPKは正式なリリース署名を使う。公開はビルド・動作・署名の確認後。`main`は安定版として保つ。作業は作業用ブランチで行い、確認後にPRで統合する。

このメモは調査の記録です。GitHubへのpush、Release作成、外部へのアップロードはまだ行っていません。

## 1. 現在の状態（2026-12-16 確認）

### Git
- ブランチ: `main`（作業中）。リモート `origin` は `https://github.com/atelier-mile/kaimono-android.git`。
- ローカル `main` と `origin/main` は同じ位置（ずれなし）。
- 最新コミット: `523aa46 Set the new app launcher icon`。
- 未コミットの変更:
  - `M app/build.gradle.kts`: リリース署名の設定と `targetSdk = 36`（ユーザーの変更、保持中）。
  - `?? docs/`: 作業記録（このファイルを含む）。
  - `?? keystore.properties.example`: ユーザーの作成物（保持中）。
- `keystore.properties` は `.gitignore` で除外されており、コミットされません（確認済み）。

### 署名
- 署名鍵: `kaimono-android-beta-v3`（`C:\Users\nozak\.android\release-keys\kaimono-android-beta-v3.jks`）。
- 署名の確認: 現在のAPKの署名者のSHA-256は `0A2AD348…1229FB`。Gradleの `signingReport` の値と一致しています。
- バックアップ: OneDrive に暗号化コピーあり（`Android Signing Backups`）。ただし、紙のパスワードで実際に取り出せるかは、まだ確認していません（テストは手元の練習用ファイルで実施済み）。

### APK
- 公開用の候補: `app/build/outputs/apk/release/app-release.apk`（2026-12-14 18:16 作成）。
  - versionCode 1 / versionName 1.0.0 / targetSdk 36 / minSdk 24。
  - エミュレーター（Android 17）で起動確認済み。
- 古いAPK（`app/release/app-release.apk`）は、このフォルダにはもうありません。削除していません（確認のみ）。

### GitHub
- GitHub CLI（`gh`）はインストール済みですが、ログインしていません。
- リポジトリの公開範囲（公開／非公開）は未確認です。

## 2. 公開前に必要な作業

| # | 作業 | 状態 | 担当 |
|---|------|------|------|
| 1 | リポジトリの公開範囲を確認する。非公開だとReleaseのAPKは誰でもダウンロードできない | 未確認 | ユーザー（GitHubの画面で確認） |
| 2 | 未コミットの変更（`app/build.gradle.kts`）を作業用ブランチでコミットする。`docs/` をどうするかも決める | 未実施 | ユーザーの指示が必要 |
| 3 | 紙のパスワードで暗号化コピーを取り出し、鍵の指紋が一致するか確認する | 未実施（ベータ版の確認と同じ作業） | ユーザー（パスワードは入力のみ） |
| 4 | 確定したコードからリリース用APKを作り直す | 未実施 | Claude |
| 5 | APKの署名と動作を確認する（エミュレーターで起動、主要画面） | 一部実施 | Claude |
| 6 | リリースノートを書く（初回リリース、主な機能） | 未実施 | Claude（下書き）→ユーザー確認 |
| 7 | 作業用ブランチをPRにして `main` に統合する | 未実施 | ユーザーが確認後に指示 |
| 8 | タグ `v1.0.0` を作り、GitHub Releaseを作成してAPKを添付する | 未実施 | ユーザーの最終確認後 |
| 9 | 既存のnote記事から、Releaseページへ案内する | 未実施 | ユーザー（note側の作業） |

## 3. 注意点

- 鍵の保管: 鍵を失うと、利用者はアップデートを受け取れなくなります。公開前に、暗号化コピーの取り出しを必ず確認してください（作業3）。
- 更新のたび: `versionCode` を増やし、`versionName` を変えてから、新しいReleaseを作ります。
- 署名鍵の変更はしません。同じ鍵で署名しないと、既存の利用者はアップデートできません。
- 警告: lintの警告は31件、エラーは0件です（前回の結果）。公開を止める問題ではありません。
- 旧プロジェクト `C:\dev\kaimono-app` は、この作業では変更していません。

## 4. Google Playに関する扱い

- 現時点では行いません。
- `targetSdk = 36` の変更は、将来Playに出す場合にも必要なため、そのまま残しています。
- `docs/play-store/` の下書きは、将来のために残しています。

## 5. 作業記録（2026-12-16 ローカルコミット）

- 作業用ブランチ: `feature/github-release-prep`（`main` から作成。未コミット変更は作業ツリーにそのまま引き継いだ）。
- 確認した内容:
  - `app/build.gradle.kts`: 署名設定（`keystore.properties` を読む処理）と `targetSdk = 36`。パスワードの値は含まれていない。
  - `keystore.properties.example`: 値は空またはサンプル。秘密情報なし。
  - `docs/`: パスワードの値は含まれていない。
- コミットに含めるもの: `app/build.gradle.kts`、`keystore.properties.example`、`docs/` 全体（作業記録、このメモ、Play用の下書きと画像）。
- コミットに含めないもの: `keystore.properties`（Gitの除外設定で対象外）、`.jks` などの鍵ファイル、APK、ビルド結果。
- 未実施（今回の許可に含まれないもの）: push、PR作成、マージ、タグ作成、Release公開、APKのアップロード。
- コミットIDと残る未コミット変更は、`git log -1` と `git status` で確認する。
