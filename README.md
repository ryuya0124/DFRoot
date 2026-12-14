<p align="center"><img src=".github/icon.png" width="88" alt="DFRoot Galaxy" /></p>

# DFRoot Galaxy

[English](README.en.md) · [ダウンロード](https://github.com/ryuya0124/DFRoot/releases) · [開発者向け情報](docs/DEVELOPMENT.md)

[diabl0w/DFRoot](https://github.com/diabl0w/DFRoot)を基にした、Galaxy S26 Ultra向けの**一時root**ツールです。ブートローダーやパーティションを書き換えず、DirtyFrag（CVE-2026-43284）を使って、その起動中だけKernelSU系のドライバを読み込みます。通常再起動するとrootとSusFSの読み込み状態は消えます。

## 対応範囲

- Galaxy S26 Ultra系（`SM-S948…`、`SC-53G`、`SCG37`）の`android16` / Linux 6.12 / 4 KBページのカーネル。アプリは実行前に機種とカーネルを確認します。
- 実機確認済み: 日本版`SM-S948Q`、Android 17、ビルド`S948QOPS1BZK6`、2026年11月5日パッチ。KernelSUとKernelSU-NextでUID 0、SusFS 2.4.0を確認しました。
- 対応するカーネルでも、ファームウェアの修正によってDirtyFragが使えない場合があります。他の地域・ビルドやBakaSU、KowSU、SukiSU Novaは実機確認がありません。

## インストールと起動

1. [Releases](https://github.com/ryuya0124/DFRoot/releases)からAPKを入れます。既存のDFRootと**署名が異なる場合は上書きできません**。アンインストール前に設定を控えてください。
2. 対応するマネージャーを入れます。確認済みは[公式KernelSU v3.3.2](https://github.com/tiann/KernelSU/releases/tag/v3.3.2)（マネージャー`32767`）またはKernelSU-Next（`33763–33764`）です。Samsung版KernelSU `32687`はUAPIが異なり、このドライバでは使えません。マネージャーの有無とバージョンはroot起動前に画面と処理の両方で確認します。
3. **通常再起動**してからDFRootを開き、バックエンドを選んで「一時rootを起動」を押します。初めて別のバックエンドを試すときは、設定の「起動時にモジュールを無効化」をオンにしてください。
4. マネージャーで「動作中」を確認します。SusFSを使う場合は、マネージャーでDFRootにroot権限を許可してください。SusFSは初期設定でオンで、有効な状態ではボタンがグレーアウトします。

バックエンドや読み込み済みカーネルモジュールの切り替えには**通常再起動**が必要です。ソフト再起動では置き換わりません。バンドルした版と検証結果は[対応表](docs/GALAXY-BACKENDS.md)と[実機記録](docs/PHONE-TEST-2026-12-14.md)を参照してください。

## 復旧と設定

「モジュールを無効化」は各モジュールに通常の`disable`ファイルを作ります。モジュールのフォルダーは移動・削除しません。既に読み込まれたモジュールを止めるには再起動が必要です。安定後、マネージャーから必要なモジュールを再度有効にできます。

「起動時に実行」は初期状態でオフです。オンにした場合は、自動root後に端末の動作を確認し、設定で「この起動の安定動作を確認」を押してください。確認前の再起動や起動エラーを検出すると、次回の自動実行を止めます。正常な手動再起動でも、確認前なら安全側に停止します。

画面はMaterial 3で、日本語・英語・韓国語・簡体字中国語に対応しています。Android 13以降はOSのアプリ別言語設定から切り替えられます。

## クレジットとライセンス

- **元プロジェクト:** [diabl0w/DFRoot](https://github.com/diabl0w/DFRoot)。本リポジトリはそのforkであり、元プロジェクトの公式リリースではありません。
- Galaxy向けバックエンドとSusFSのビルド: [xorpix/Root-My-Galaxy-Ultra](https://github.com/xorpix/Root-My-Galaxy-Ultra)。取り込んだ版、ハッシュ、元ソースは[対応表](docs/GALAXY-BACKENDS.md)に記載しています。
- 元DFRootが参照する実装: [lsposed/lspromise](https://github.com/lsposed/lspromise)、[polygraphene/DFReroot](https://github.com/polygraphene/DFReroot)、[combeng6th/DirtyInit](https://github.com/combeng6th/DirtyInit)。

DFRoot本体は[GPL-2.0](LICENSE)です。バンドルしたバックエンドには各元プロジェクトのライセンスが適用されます。
