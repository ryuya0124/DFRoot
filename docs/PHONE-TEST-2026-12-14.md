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

For the later ordinary KernelSU test, the Samsung manager 32687 / UAPI 5 was
first shown as incompatible and launch was disabled. Its APK and app data were
backed up locally, along with a fresh archive of `/data/adb/modules` and
`/data/adb/ksu`. The official v3.3.2 manager APK (32767, UAPI 7) has a
different signer and was installed after removing the old manager. The 17
module directories were given ordinary `disable` markers before a full
reboot. DFRoot's preflight recognized v3.3.2 and then launched the bundled
KernelSU driver with `ksud start: SUCCESS`. The manager showed **Working,
LKM, Jailbreak mode, driver 32769-7, manager 32767-7**. A shell returned
`uid=0` in `u:r:ksu:s0`.

The manual SusFS action on this KernelSU session loaded v2.4.0 / GKI-LKM;
all nine required features and all three status queries passed. The button
then displayed **SusFS active** and was disabled. After the test, the 16
markers added solely for testing were removed. The sole original marker,
`onyxzygisk/disable`, remains. DFRoot's `disable_modules` setting was
restored to off, `susfs_enabled` to on, and the selected manager is KernelSU.
The local backups remain under `out/kernelmanager-before-332/` and are not
committed. BakaSU, KowSU and SukiSU Nova were not tested.

The first run establishes root and SusFS with modules disabled. It does not show
that the 16 previously active modules work together under KernelSU-Next.

The later Material 3 build was installed in place with the same signing key.
On the phone, Japanese dark-mode home and settings screens had no visible
clipping; the settings icon, backend selector and recovery actions were
reachable. A temporary per-app English locale showed translated labels; the
locale was restored to system default afterward. The live SusFS status check
returned active and greyed out its button. The boot-loop guard policy passed
local unit tests; a real kernel panic or boot-loop test was not performed.
