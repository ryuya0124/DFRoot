# Galaxy S26 Ultra phone test, 2026-12-14

Device: SM-S948Q, Android 17, One UI build S948QOPS1BZK6, security patch
2026-11-05, kernel `6.12.69-android16-6-p342046c-abogkiS948QOPS1BZK6-4k`.

The previous DFRoot APK and its preference file were saved locally before the
test. A compressed copy of `/data/adb/modules` and `/data/adb/ksu` was also
saved locally, SHA-256
`749fe5ed8a55eef3639da078260377e6637af9637259c0bca9d7c1ab06e76c60`.
The existing Samsung KernelSU manager and its profiles were retained.

After a full reboot, 17 modules had normal `disable` files and DFRoot selected
KernelSU-Next. The first launch reached `ksud start: SUCCESS` without a
freeze/reboot. The Next manager showed **Working, LKM, Jailbreak mode,
33763-7**; its manager was official CI build `33764-7`. The shell returned
`uid=0` in `u:r:ksu:s0`. The running daemon reported UAPI 7.

Automatic SusFS activation initially could not find `su` from DFRoot's app
process. The app now uses `/system/bin/su` and reports when DFRoot needs a
superuser grant. A grant was created for `df.root` in the Next manager, then
the manual SusFS action loaded the bundled guard. The loader exited 0, the
module appeared under `/sys/module/susfs_guard_lkm`, and the status helper
reported **v2.4.0 / GKI-LKM** with all nine required standard features and
successful version, variant and feature queries. Automatic activation after
root with a pre-existing grant has not yet been tested in a fresh boot.

The one-click recovery button wrote `disable` to all 17 module directories.
The 16 markers added for the test were removed afterwards. The only marker
left was the pre-existing `/data/adb/modules/onyxzygisk/disable`. No module
directory was moved or removed. DFRoot's **Disable KSU Modules** setting
remains on, so the next root launch will mark them disabled again.

The ordinary KernelSU backend was not run on this phone. Its installed
Samsung manager has version 32687 / UAPI 5. The pinned driver requires UAPI 7;
the official current manager has a different APK signer, so installing it over
the Samsung manager would remove or replace that manager's existing profiles.
The fork shows this incompatibility and disables root launch for that choice.
The official v3.3.2 manager APK (32767) was inspected and has UAPI 7, but was
not installed on this phone. BakaSU, KowSU and SukiSU Nova were not tested.

This run establishes root and SusFS with modules disabled. It does not show
that the 16 previously active modules work together under KernelSU-Next.

The later Material 3 build was installed in place with the same signing key.
On the phone, Japanese dark-mode home and settings screens had no visible
clipping; the settings icon, backend selector and recovery actions were
reachable. A temporary per-app English locale showed translated labels; the
locale was restored to system default afterward. The live SusFS status check
returned active and greyed out its button. The boot-loop guard policy passed
local unit tests; a real kernel panic or boot-loop test was not performed.
