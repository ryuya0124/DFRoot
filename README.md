<p align="center"><img src=".github/icon.png" width="88" alt="DFRoot" /></p>

# DFRoot fork

[English](README.en.md) · [ダウンロード](https://github.com/ryuya0124/DFRoot/releases) · [開発者向け情報](docs/DEVELOPMENT.md)

[diabl0w/DFRoot](https://github.com/diabl0w/DFRoot)を基にした**一時root**ツールです。上流の複数 KMI 対応を維持し、Galaxy S26 Ultra では専用の KernelSU 系バックエンドと SusFS を選べます。ブートローダーやパーティションを書き換えず、DirtyFrag（CVE-2026-43284）でその起動中だけドライバを読み込みます。通常再起動すると読み込み状態は消えます。

## 対応範囲

- 同梱する DFRoot モジュールの KMI: `android12-5.10`、`android13-5.10`、`android13-5.15`、`android14-5.15`、`android14-6.1`、`android15-6.6`、`android16-6.12`、`android17-6.18`。arm64 端末の KMI を起動前に照合します。KMI 一致だけでは脆弱性や端末での動作は保証されません。
- Galaxy S26 Ultra系（`SM-S948…`、`SC-53G`、`SCG37`）の`android16` / Linux 6.12 / 4 KBページでは、固定版のバックエンドと SusFS を使用します。それ以外の端末は、上流 DFRoot と同じくインストール済み管理アプリの `libksud.so` を使用します。SusFS は S26 Ultra 専用です。
- 実機確認済み: 日本版`SM-S948Q`、Android 17、ビルド`S948QOPS1BZK6`、2026年11月5日パッチ。KernelSUとKernelSU-NextでUID 0、SusFS 2.4.0を確認しました。
- 対応するカーネルでも、ファームウェアの修正によってDirtyFragが使えない場合があります。他の機種・地域・ビルドやBakaSU、KowSU、SukiSU Novaはこの fork で実機確認がありません。

## インストールと起動

1. [Releases](https://github.com/ryuya0124/DFRoot/releases)からAPKを入れます。既存のDFRootと**署名が異なる場合は上書きできません**。アンインストール前に設定を控えてください。
2. 対応するマネージャーを入れます。S26 Ultra で確認済みなのは[公式KernelSU v3.3.2](https://github.com/tiann/KernelSU/releases/tag/v3.3.2)（`32767`）またはKernelSU-NextのCI版（`33763–33764`、UAPI 7）です。CI版のspoofed APKもランダムなパッケージ名を署名で識別できますが、この組み合わせのroot起動は未実機検証です。公式リリースv3.4.2（`33355`）の管理アプリはUAPI 5のため、この固定ドライバでは起動前に拒否します。Samsung版KernelSU `32687`もUAPIが異なります。他機種では `libksud.so` を含む管理アプリを選びます。アプリは起動前に管理アプリの有無・版番号・デーモンの有無を確認します。
3. **通常再起動**してからDFRootを開き、バックエンドを選んで「一時rootを起動」を押します。初めて別のバックエンドを試すときは、設定の「起動時にモジュールを無効化」をオンにしてください。
4. マネージャーで「動作中」を確認します。S26 Ultra でSusFSを使う場合は、マネージャーでDFRootにroot権限を許可してください。SusFSは初期設定でオンで、有効な状態ではボタンがグレーアウトします。

バックエンドや読み込み済みカーネルモジュールの切り替えには**通常再起動**が必要です。ソフト再起動では置き換わりません。S26 専用バックエンドの版と検証結果は[対応表](docs/GALAXY-BACKENDS.md)と[実機記録](docs/PHONE-TEST-2026-12-14.md)を参照してください。

## 復旧と設定

「モジュールを無効化」は各モジュールに通常の`disable`ファイルを作ります。モジュールのフォルダーは移動・削除しません。既に読み込まれたモジュールを止めるには再起動が必要です。安定後、マネージャーから必要なモジュールを再度有効にできます。

「起動時に実行」は初期状態でオフです。オンにした場合は、自動root後に端末の動作を確認し、設定で「この起動の安定動作を確認」を押してください。確認前の再起動や起動エラーを検出すると、次回の自動実行を止めます。正常な手動再起動でも、確認前なら安全側に停止します。

画面はMaterial 3で、日本語・英語・韓国語・簡体字中国語に対応しています。Android 13以降はOSのアプリ別言語設定から切り替えられます。

## クレジットとライセンス

- **元プロジェクト:** [diabl0w/DFRoot](https://github.com/diabl0w/DFRoot)。本リポジトリはそのforkであり、元プロジェクトの公式リリースではありません。
- Galaxy向けバックエンドとSusFSのビルド: [xorpix/Root-My-Galaxy-Ultra](https://github.com/xorpix/Root-My-Galaxy-Ultra)。取り込んだ版、ハッシュ、元ソースは[対応表](docs/GALAXY-BACKENDS.md)に記載しています。
- 元DFRootが参照する実装: [lsposed/lspromise](https://github.com/lsposed/lspromise)、[polygraphene/DFReroot](https://github.com/polygraphene/DFReroot)、[combeng6th/DirtyInit](https://github.com/combeng6th/DirtyInit)。
- バックエンド圧縮の展開: [XZ for Java](https://tukaani.org/xz/java.html)（0BSD）。

DFRoot本体は[GPL-2.0](LICENSE)です。バンドルしたバックエンドには各元プロジェクトのライセンスが適用されます。
