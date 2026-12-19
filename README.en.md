# DFRoot fork

[日本語](README.md) · [Download](https://github.com/ryuya0124/DFRoot/releases) · [Developer notes](docs/DEVELOPMENT.md)

This temporary-root fork of [diabl0w/DFRoot](https://github.com/diabl0w/DFRoot) retains upstream's multiple-KMI support and adds pinned KernelSU-family backends and SusFS for the Galaxy S26 Ultra. DirtyFrag (CVE-2026-43284) loads a driver for the current boot without changing a partition or unlocking the bootloader. A full reboot clears loaded modules.

## Supported devices

Bundled DFRoot module KMIs: `android12-5.10`, `android13-5.10`, `android13-5.15`, `android14-5.15`, `android14-6.1`, `android15-6.6`, `android16-6.12`, and `android17-6.18`. The app checks the KMI and arm64 ABI before starting. A matching KMI does not establish that the firmware is vulnerable or that root will work.

On S26 Ultra family models (`SM-S948…`, `SC-53G`, `SCG37`) with an `android16` / Linux 6.12 / 4 KB-page kernel, the app uses pinned backends and enables SusFS. Other devices use the installed manager's `libksud.so`, as upstream DFRoot does. The bundled SusFS payload is limited to S26 Ultra.

On a Japanese `SM-S948Q`, Android 17 build `S948QOPS1BZK6` with the November 5, 2026 security patch, KernelSU and KernelSU-Next both produced UID 0 and loaded SusFS 2.4.0. Other models, regional builds, and the BakaSU, KowSU, and SukiSU Nova backends have not been tested in this fork.

## Install and use

1. Install the APK from [Releases](https://github.com/ryuya0124/DFRoot/releases). An APK signed with a different certificate cannot update an existing DFRoot installation; save your settings before uninstalling an older copy.
2. Install a compatible manager. On S26 Ultra, choose [official KernelSU v3.3.2](https://github.com/tiann/KernelSU/releases/tag/v3.3.2) (`32767`), [KernelSU-Next v3.4.2 release](https://github.com/KernelSU-Next/KernelSU-Next/releases/tag/v3.4.2) (`33355`, UAPI 5), or an official CI build (`33763–33764`, UAPI 7). Official spoofed Next managers are identified by their signing certificate despite randomized package names. The UAPI 5 pair also reached temporary root on the S26 Ultra. The older Samsung KernelSU manager `32687` is not a compatible build. On other devices, select a manager containing `libksud.so`. DFRoot checks the manager installation, version code, and daemon before root starts.
3. Perform a **full reboot**, select the backend in DFRoot, and tap **Start temporary root**. Enable **Disable modules on launch** when trying a different backend for the first time.
4. Confirm **Working** in the selected manager. On S26 Ultra, grant DFRoot superuser access to use SusFS. SusFS defaults to on there; its button is disabled once the live status check confirms it is active.

Switching an already loaded backend or kernel module requires a **full reboot**. A soft reboot does not replace it. See the [backend table](docs/GALAXY-BACKENDS.md) and [phone test record](docs/PHONE-TEST-2026-12-14.md).

If both standard and spoofed KernelSU-Next managers are installed, DFRoot passes the selected manager package to the temporary-root driver. After launch, confirm that the selected manager shows **Working**.

Before KernelSU mounts modules, DFRoot checks that stock `file_contexts` are visible and runs `restorecon -R /data/media`. Android skips the scan when its cached hash matches. A scan can take about a minute and appears in the app's progress display. DFRoot does not run it when stock contexts cannot be assured.

## Recovery and settings

**Disable modules** creates normal `disable` files in module directories without moving or deleting modules. Reboot to stop modules already loaded. Re-enable modules in your manager after the phone is stable.

**Start at boot** is off initially. After an automatic root launch, check that the phone works normally and tap **Confirm this boot is stable** in Settings. An unconfirmed reboot or launch error turns off the next automatic attempt. An ordinary reboot before confirmation also stops it.

The Material 3 interface supports English, Japanese, Korean, and Simplified Chinese, including Android's per-app language setting on Android 13 and newer.

## Credits and license

- **Original project:** [diabl0w/DFRoot](https://github.com/diabl0w/DFRoot). This is a fork, not an official release of the original project.
- Galaxy backend and SusFS builds: [xorpix/Root-My-Galaxy-Ultra](https://github.com/xorpix/Root-My-Galaxy-Ultra). Exact versions, hashes, and source locations are in the [backend table](docs/GALAXY-BACKENDS.md).
- Sources credited by the original DFRoot: [lsposed/lspromise](https://github.com/lsposed/lspromise), [polygraphene/DFReroot](https://github.com/polygraphene/DFReroot), and [combeng6th/DirtyInit](https://github.com/combeng6th/DirtyInit).
- Backend archive decoding: [XZ for Java](https://tukaani.org/xz/java.html) (0BSD).

DFRoot itself is [GPL-2.0](LICENSE). Bundled backend components retain their upstream licenses.
