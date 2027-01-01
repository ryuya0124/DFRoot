<p align="center"><img src=".github/icon.png" width="88" alt="DFRoot" /></p>

# DFRoot fork

[English](README.en.md) · [ダウンロード](https://github.com/ryuya0124/DFRoot/releases) · [開発者向け情報](docs/DEVELOPMENT.md)

[diabl0w/DFRoot](https://github.com/diabl0w/DFRoot)を基にした**一時root**ツールです。上流の複数 KMI 対応を維持し、同じカーネル条件を満たすSamsung端末ではKernelSU系の固定バックエンドを試せます。ブートローダーやパーティションを書き換えず、DirtyFrag（CVE-2026-43284）でその起動中だけドライバを読み込みます。通常再起動すると読み込み状態は消えます。

## 対応範囲

- 同梱する DFRoot モジュールの KMI: `android12-5.10`、`android13-5.10`、`android13-5.15`、`android14-5.15`、`android14-6.1`、`android15-6.6`、`android16-6.12`、`android17-6.18`。arm64 端末の KMI を起動前に照合します。KMI 一致だけでは脆弱性や端末での動作は保証されません。
- Samsung製・arm64・Android API 36以上・`android16` / Linux 6.12 / 4 KBページの端末では、管理アプリの版に応じて固定バックエンドを選びます。S26/S26+や同系統の他機種も手動試行できます。機種・ファームごとのDirtyFrag成功やKernelSU読み込みは別途確認が必要です。異なるKMIでは上流 DFRoot と同じく管理アプリの `libksud.so` を使用します。旧版向け同梱SusFSはS26 Ultra系専用です。
- 実機確認済み: 日本版`SM-S948Q`、Android 17、ビルド`S948QOPS1BZK6`、2026年11月5日パッチ。KernelSUとKernelSU-NextでUID 0を確認しました。以前の同梱SusFSでの確認結果は、下記の外部モジュールの動作を保証しません。
- 対応するカーネルでも、ファームウェアの修正によってDirtyFragが使えない場合があります。他の機種・地域・ビルドやBakaSU、KowSU、SukiSU Novaはこの fork で実機確認がありません。

## インストールと起動

1. [Releases](https://github.com/ryuya0124/DFRoot/releases)からAPKを入れます。既存のDFRootと**署名が異なる場合は上書きできません**。アンインストール前に設定を控えてください。
2. 対応するマネージャーを入れます。S26 Ultra では[公式KernelSU v3.3.2](https://github.com/tiann/KernelSU/releases/tag/v3.3.2)（`32767`）または[KernelSU-Next v3.5.0以上](https://github.com/KernelSU-Next/KernelSU-Next/releases/tag/v3.5.0)（`33808`以上、UAPI 7）を選べます。Nextのspoofed APKもランダムなパッケージ名を署名で識別します。Next 3.5.0未満は選択できず、旧ドライバーもAPKに同梱しません。spoofed版3.5.0でS26 Ultra実機の一時rootを確認済みです。将来版の互換性は未検証です。Samsung版KernelSU `32687`は対応版ではありません。他機種では `libksud.so` を含む管理アプリを選びます。アプリは起動前に管理アプリの有無・版番号・デーモンの有無を確認します。
3. **通常再起動**してからDFRootを開き、バックエンドを選んで「一時rootを起動」を押します。初めて別のバックエンドを試すときは、設定の「起動時にモジュールを無効化」をオンにしてください。
4. マネージャーで「動作中」を確認します。旧版向け同梱SusFSを使う場合は、マネージャーでDFRootにroot権限を許可してください。Next 3.5.0以降では同梱のSusFSを読み込まず、[SuSFS 2.4.0の外部モジュール](https://github.com/inforcqb/susfs4ksu-for-lkm/releases/tag/v2.4.0-r9)の配布ページへ案内します。**外部SuSFSは現在Galaxy S26 Ultra/BZK6でロード失敗（KallRecon `NO_LAYOUT`）を確認しており、不安定です。インストールしても有効化できるとは限りません。**

バックエンドや読み込み済みカーネルモジュールの切り替えには**通常再起動**が必要です。ソフト再起動では置き換わりません。S26 専用バックエンドの版と検証結果は[対応表](docs/GALAXY-BACKENDS.md)と[実機記録](docs/PHONE-TEST-2026-12-14.md)を参照してください。

KernelSU-Nextの通常版とspoofed版が両方入っている場合も、選択したマネージャーのパッケージを一時rootのドライバーに指定します。起動後は選んだマネージャーが「動作中」と表示されることを確認してください。

### アプリ版とKernelSU-Nextの対応

| DFRoot | 入手先 | 対応するKernelSU-Nextマネージャー | 同梱ドライバー |
| --- | --- | --- | --- |
| [4.7-fork.14](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.14) | GitHub公開版 | v3.5.0以上（33808以上、UAPI 7） | 33808 |
| [4.7-fork.10](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.10) | GitHub公開版 | v3.4.2（33355、UAPI 5）／v3.4.2 CI（33763–33764、UAPI 7） | 33390／33763 |
| [4.7-galaxy.3／4.7-fork.4〜.5](https://github.com/ryuya0124/DFRoot/releases) | GitHub公開版 | v3.4.2 CI（33763–33764、UAPI 7） | 33763 |

旧版のAPKはGitHubの[リリース一覧](https://github.com/ryuya0124/DFRoot/releases)から取得できます。4.7-fork.11〜.13は公開リリースではなく実機検証用のローカル版です。上の表はGalaxy向け固定バックエンドの対応範囲です。

モジュールのマウント前に純正SELinux設定を確認し、`restorecon -R /data/media`を実行します。キャッシュが一致していればOSが走査をスキップします。再走査が必要な場合は約1分かかることがあり、実行中は画面に表示します。純正設定を確認できない場合は実行しません。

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
