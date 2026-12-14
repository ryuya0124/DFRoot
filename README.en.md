# DFRoot Galaxy

[日本語](README.md) · [Download](https://github.com/ryuya0124/DFRoot/releases) · [Developer notes](docs/DEVELOPMENT.md)

This is a Galaxy S26 Ultra temporary-root fork of [diabl0w/DFRoot](https://github.com/diabl0w/DFRoot). It uses DirtyFrag (CVE-2026-43284) to load a KernelSU-family driver for the current boot. It does not unlock the bootloader or change a partition. A full reboot clears the loaded root and SusFS kernel modules.

## Supported devices

The app accepts S26 Ultra family models (`SM-S948…`, `SC-53G`, `SCG37`) with an `android16` / Linux 6.12 / 4 KB-page kernel. Kernel and model checks run before root starts. A matching kernel does not prove that a particular firmware remains vulnerable.

On a Japanese `SM-S948Q`, Android 17 build `S948QOPS1BZK6` with the November 5, 2026 security patch, KernelSU and KernelSU-Next both produced UID 0 and loaded SusFS 2.4.0. Other regional builds and the BakaSU, KowSU, and SukiSU Nova backends have not been tested on that phone.

## Install and use

1. Install the APK from [Releases](https://github.com/ryuya0124/DFRoot/releases). An APK signed with a different certificate cannot update an existing DFRoot installation; save your settings before uninstalling an older copy.
2. Install a compatible manager. Verified choices are [official KernelSU v3.3.2](https://github.com/tiann/KernelSU/releases/tag/v3.3.2) (manager code `32767`) and KernelSU-Next (`33763–33764`). The older Samsung KernelSU manager `32687` has a different UAPI. DFRoot checks installation and version both in the interface and immediately before root starts.
3. Perform a **full reboot**, select the backend in DFRoot, and tap **Start temporary root**. Enable **Disable modules on launch** when trying a different backend for the first time.
4. Confirm **Working** in the selected manager. To use SusFS, grant DFRoot superuser access there. SusFS defaults to on; its button is disabled once the live status check confirms it is active.

Switching an already loaded backend or kernel module requires a **full reboot**. A soft reboot does not replace it. See the [backend table](docs/GALAXY-BACKENDS.md) and [phone test record](docs/PHONE-TEST-2026-12-14.md).

## Recovery and settings

**Disable modules** creates normal `disable` files in module directories without moving or deleting modules. Reboot to stop modules already loaded. Re-enable modules in your manager after the phone is stable.

**Start at boot** is off initially. After an automatic root launch, check that the phone works normally and tap **Confirm this boot is stable** in Settings. An unconfirmed reboot or launch error turns off the next automatic attempt. An ordinary reboot before confirmation also stops it.

The Material 3 interface supports English, Japanese, Korean, and Simplified Chinese, including Android's per-app language setting on Android 13 and newer.

## Credits and license

- **Original project:** [diabl0w/DFRoot](https://github.com/diabl0w/DFRoot). This is a fork, not an official release of the original project.
- Galaxy backend and SusFS builds: [xorpix/Root-My-Galaxy-Ultra](https://github.com/xorpix/Root-My-Galaxy-Ultra). Exact versions, hashes, and source locations are in the [backend table](docs/GALAXY-BACKENDS.md).
- Sources credited by the original DFRoot: [lsposed/lspromise](https://github.com/lsposed/lspromise), [polygraphene/DFReroot](https://github.com/polygraphene/DFReroot), and [combeng6th/DirtyInit](https://github.com/combeng6th/DirtyInit).

DFRoot itself is [GPL-2.0](LICENSE). Bundled backend components retain their upstream licenses.
