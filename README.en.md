# DFRoot fork

[日本語](README.md) · [Download APK](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.14) · [Developer notes](docs/DEVELOPMENT.md)

This temporary-root app is a fork of [diabl0w/DFRoot](https://github.com/diabl0w/DFRoot). DirtyFrag (CVE-2026-43284) loads a KernelSU-family driver for the current boot. It does not unlock the bootloader or modify partitions; a full reboot clears the loaded driver.

## Device support

The bundled modules cover arm64 KMIs `android12-5.10`, `android13-5.10`, `android13-5.15`, `android14-5.15`, `android14-6.1`, `android15-6.6`, `android16-6.12`, and `android17-6.18`. Samsung devices with API 36+, an `android16` / Linux 6.12 kernel and 4 KB pages use the pinned drivers below. Other KMIs use the manager's `libksud.so` as upstream DFRoot does. **A matching KMI does not guarantee temporary root.**

The tested phone is a Japanese Galaxy S26 Ultra (`SM-S948Q`, build `S948QOPS1BZK6`). Both official KernelSU and KernelSU-Next reached UID 0 there. Other models and builds can be tried manually but are unverified.

## Manager compatibility

**Current [DFRoot 4.7-fork.14](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.14), pinned Samsung route:** The numbers are manager version codes. CI links open the Artifacts section of the matching build.

| Family | Manager download | Version code | UAPI | Bundled driver |
| --- | --- | ---: | ---: | ---: |
| KernelSU | [v3.3.2 release APK](https://github.com/tiann/KernelSU/releases/download/v3.3.2/KernelSU_v3.3.2_32767-release.apk) | 32767 | 7 | 32769 |
| KernelSU | [v3.3.2 CI (manager artifact)](https://github.com/tiann/KernelSU/actions/runs/49072491131#artifacts) | 32772 | 7 | 32769 |
| KernelSU-Next | [v3.5.0 standard APK](https://github.com/KernelSU-Next/KernelSU-Next/releases/download/v3.5.0/KernelSU_Next_v3.5.0_33808-release.apk) | 33808+ | 7 | 33808 |
| KernelSU-Next | [v3.5.0 spoofed APK](https://github.com/KernelSU-Next/KernelSU-Next/releases/download/v3.5.0/KernelSU_Next_v3.5.0-spoofed_33808-release.apk) | 33808+ | 7 | 33808 |

Next **v3.5.0 or newer** is accepted. The linked APK is the checked v3.5.0 build; later releases are untested. DFRoot verifies the signer of a spoofed manager and uses the manager selected in the UI. The Samsung KernelSU manager `32687` (UAPI 5) is incompatible with this pinned route.

**Older DFRoot releases:** The current APK no longer bundles these older Next drivers.

| DFRoot | Family | Manager download | Version code | UAPI | Bundled driver |
| --- | --- | --- | ---: | ---: | ---: |
| [4.7-fork.10](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.10) | KernelSU-Next | [v3.4.2 standard APK](https://github.com/KernelSU-Next/KernelSU-Next/releases/download/v3.4.2/KernelSU_Next_v3.4.2_33355-release.apk) / [spoofed APK](https://github.com/KernelSU-Next/KernelSU-Next/releases/download/v3.4.2/KernelSU_Next_v3.4.2-spoofed_33355-release.apk) | 33355 | 5 | 33390 |
| [4.7-fork.10](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.10), [4.7-galaxy.3](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-galaxy.3), [4.7-fork.4](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.4), [4.7-fork.5](https://github.com/ryuya0124/DFRoot/releases/tag/4.7-fork.5) | KernelSU-Next | [v3.4.2 CI (manager / manager-spoofed artifacts)](https://github.com/KernelSU-Next/KernelSU-Next/actions/runs/49091211103#artifacts) | 33764 (33763 also accepted) | 7 | 33763 |

See the [backend notes](docs/GALAXY-BACKENDS.md) for older app-specific conditions and other untested pinned backends such as BakaSU. Downloading CI artifacts may require GitHub login; artifacts have a retention period.

## Use and recovery

1. Install a **matching app and manager** from the table. An APK signed with a different certificate cannot update an existing DFRoot installation.
2. **Fully reboot**, open DFRoot, select the manager, and tap **Start temporary root**. You can enable **Disable modules on launch** when trying another driver for the first time.
3. Confirm **Working** in the selected manager. Switching loaded drivers requires a full reboot; a soft reboot cannot replace one.

The recovery action writes normal `disable` files into module directories. Reboot to stop modules already loaded. **Start at boot** is off by default and stops after an unconfirmed reboot or launch error.

Before module mounts, DFRoot verifies stock `file_contexts` and runs `restorecon -R /data/media`. Android skips a scan when the cache matches; the UI shows progress if a scan is required. It does not run when stock contexts cannot be verified.

**SuSFS:** With Next 3.5.0+, the app links to the [external SuSFS 2.4.0-r9 module](https://github.com/inforcqb/susfs4ksu-for-lkm/releases/tag/v2.4.0-r9) instead of loading its bundled version. That external module currently fails to load on Galaxy S26 Ultra/BZK6 (KallRecon `NO_LAYOUT`), so this path remains unstable.

## Credits

Original project: [diabl0w/DFRoot](https://github.com/diabl0w/DFRoot). Galaxy backends derive from [xorpix/Root-My-Galaxy-Ultra](https://github.com/xorpix/Root-My-Galaxy-Ultra). See the [developer notes](docs/DEVELOPMENT.md) and [backend notes](docs/GALAXY-BACKENDS.md) for other upstream credits, versions, and hashes. DFRoot itself is [GPL-2.0](LICENSE).
