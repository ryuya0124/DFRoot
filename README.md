<p align="center"><img src=".github/icon.png" width="88" alt="DFRoot" /></p>

# DFRoot fork

[English](README.en.md) · [APKをダウンロード](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.14) · [開発者向け情報](docs/DEVELOPMENT.md)

[diabl0w/DFRoot](https://github.com/diabl0w/DFRoot)を基にした一時rootアプリです。DirtyFrag（CVE-2026-43284）で現在の起動中だけKernelSU系ドライバーを読み込みます。ブートローダーやパーティションは変更せず、通常再起動で読み込み状態が消えます。

## 対応端末

同梱モジュールはarm64の `android12-5.10`、`android13-5.10`、`android13-5.15`、`android14-5.15`、`android14-6.1`、`android15-6.6`、`android16-6.12`、`android17-6.18` KMIに対応します。Samsung製・Android API 36以上・`android16` / Linux 6.12 / 4 KBページでは、下表の固定ドライバーを使用します。それ以外のKMIでは上流と同じく管理アプリの `libksud.so` を使用します。**KMI一致だけでは一時rootの成功は保証されません。**

実機確認済みは日本版Galaxy S26 Ultra（`SM-S948Q`、`S948QOPS1BZK6`）です。公式KernelSUとKernelSU-NextでUID 0を確認しています。ほかの機種・ファームでは手動試行できますが未検証です。

## マネージャー対応表

**現行の [DFRoot 4.7-fork.14](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.14)／Samsung固定ドライバー経路：** 数字はマネージャーのversionCodeです。CIリンクは該当ビルドのArtifacts欄を開きます。

| 系列 | マネージャーの配布先 | versionCode | UAPI | 同梱ドライバー |
| --- | --- | ---: | ---: | ---: |
| KernelSU | [v3.3.2 正式版APK](https://github.com/tiann/KernelSU/releases/download/v3.3.2/KernelSU_v3.3.2_32767-release.apk) | 32767 | 7 | 32769 |
| KernelSU | [v3.3.2 CI（manager成果物）](https://github.com/tiann/KernelSU/actions/runs/49072491131#artifacts) | 32772 | 7 | 32769 |
| KernelSU-Next | [v3.5.0 通常版APK](https://github.com/KernelSU-Next/KernelSU-Next/releases/download/v3.5.0/KernelSU_Next_v3.5.0_33808-release.apk) | 33808以上 | 7 | 33808 |
| KernelSU-Next | [v3.5.0 spoofed版APK](https://github.com/KernelSU-Next/KernelSU-Next/releases/download/v3.5.0/KernelSU_Next_v3.5.0-spoofed_33808-release.apk) | 33808以上 | 7 | 33808 |

Nextは**v3.5.0以上**だけを受け付けます。表のAPKは確認したv3.5.0であり、後続版の動作は未検証です。spoofed版はランダムなパッケージ名を署名で識別し、画面で選んだマネージャーを使用します。Samsung版KernelSU `32687`（UAPI 5）はこの固定経路では使えません。

**旧DFRoot APKを使う場合：** 現行版には次の旧ドライバーを同梱していません。

| DFRoot | 系列 | マネージャーの配布先 | versionCode | UAPI | 同梱ドライバー |
| --- | --- | --- | ---: | ---: | ---: |
| [4.7-fork.10](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.10) | KernelSU-Next | [v3.4.2 通常版APK](https://github.com/KernelSU-Next/KernelSU-Next/releases/download/v3.4.2/KernelSU_Next_v3.4.2_33355-release.apk)／[spoofed版APK](https://github.com/KernelSU-Next/KernelSU-Next/releases/download/v3.4.2/KernelSU_Next_v3.4.2-spoofed_33355-release.apk) | 33355 | 5 | 33390 |
| [4.7-fork.10](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.10)・[4.7-galaxy.3](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-galaxy.3)・[4.7-fork.4](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.4)・[4.7-fork.5](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.5) | KernelSU-Next | [v3.4.2 CI（manager／manager-spoofed成果物）](https://github.com/KernelSU-Next/KernelSU-Next/actions/runs/49091211103#artifacts) | 33764（33763も対応） | 7 | 33763 |

旧版ごとの条件は[バックエンド資料](docs/GALAXY-BACKENDS.md)を参照してください。CI成果物のダウンロードにはGitHubへのログインが必要な場合があり、保存期限があります。BakaSUなど未検証の固定バックエンドは[同資料](docs/GALAXY-BACKENDS.md)に記載しています。

## 使い方と復旧

1. 上の表から**アプリとマネージャーの組み合わせ**を選んでインストールします。既存DFRootと署名が違うAPKは上書きできません。
2. **通常再起動**してDFRootを開き、マネージャーを選んで「一時rootを起動」を押します。別のドライバーを初めて試す場合は「起動時にモジュールを無効化」を利用できます。
3. 選んだマネージャーに「動作中」と出ることを確認します。ドライバーの切り替えには通常再起動が必要です。ソフト再起動では置き換わりません。

復旧ボタンは各モジュールに通常の `disable` ファイルを作ります。読み込み済みのモジュールを止めるには再起動が必要です。「起動時に実行」は初期状態でオフで、確認前の再起動や起動エラー後は次回の自動実行を止めます。

モジュールのマウント前に純正 `file_contexts` を確認して `restorecon -R /data/media` を実行します。キャッシュ一致時はOSが走査をスキップし、再走査中は画面に進行状況を表示します。純正設定を確認できない場合は実行しません。

**SuSFS:** Next 3.5.0以上では同梱版を読み込まず、[外部SuSFS 2.4.0-r9](https://github.com/inforcqb/susfs4ksu-for-lkm/releases/tag/v2.4.0-r9)を案内します。Galaxy S26 Ultra/BZK6ではこの外部モジュールのロード失敗（KallRecon `NO_LAYOUT`）を確認しており、現在不安定です。

## クレジット

元プロジェクトは[diabl0w/DFRoot](https://github.com/diabl0w/DFRoot)です。Galaxy向けバックエンドは[xorpix/Root-My-Galaxy-Ultra](https://github.com/xorpix/Root-My-Galaxy-Ultra)に由来します。元DFRootの参照元と取り込んだ版・ハッシュは[開発者向け情報](docs/DEVELOPMENT.md)と[バックエンド資料](docs/GALAXY-BACKENDS.md)に記載しています。DFRoot本体は[GPL-2.0](LICENSE)です。
