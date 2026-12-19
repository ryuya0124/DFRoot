# Galaxy S26 Ultra backends

This branch starts from DFRoot `7a6513a` (v4.7 plus libbase fallback). It keeps
DFRoot's DirtyFrag chain and adds five pinned Samsung-compatible daemon/driver
pairs from [Root My Galaxy Ultra 1.4.18](https://github.com/xorpix/Root-My-Galaxy-Ultra/releases/tag/1.4.18),
source tag commit `94e0b71cf22909e622ba147237b6633306f468ca`. The
KernelSU-Next daemons and embedded LKMs are rebuilt from those pinned sources
with the manager-selection patches in `backends/pinned/`. The other daemons
are unmodified. Each daemon embeds its matching driver; a manager's own `libksud.so`
must not be substituted for one of these pairs. The additional Next UAPI 5
pair comes from [Root My Galaxy Ultra 1.2.11](https://github.com/xorpix/Root-My-Galaxy-Ultra/releases/tag/1.2.11),
source commit `c4f76aee0ea3b54f680eddc24ec1b3c4d24401d7`.

The pinned binary files are retained in `backends/pinned/`. The APK packs
them into `app/src/main/assets/backends.tar.xz`; staging extracts the chosen
file and checks its SHA-256. The archive changes storage only, not the daemon
bytes or the driver/manager pair.

| Manager package | Backend | Driver / UAPI | Daemon SHA-256 |
| --- | --- | --- | --- |
| `me.weishu.kernelsu` | KernelSU | 32769 / 7 | `ab76887f0e45cf68ed886897950493fad6a131693820eec55f6c58ebc355fe95` |
| `com.rifsxd.ksunext` | KernelSU-Next | 33763 / 7 | `ba2b3e8ba56911ee1a93c695fd95695d70502ec5b8af325c146de4d10909f74e` |
| `com.rifsxd.ksunext` (manager 33355) | KernelSU-Next | 33390 / 5 | `a0e33f2a6f0710781f40925f3d2fdb16f5e515523242a96c41cd8aca95224425` |
| `org.bakasu.bakasu` | BakaSU | 35308 / 6 | `6c8a29e28d1826323580995c49d617579fcf18a99e072b99c9006404645a0698` |
| `com.kowx712.supermanager` | KowSU | 32797 / 7 | `0983ceea1ae3f7bf69be10919eba8db10e5e72433acbf56275c69df45f25f9a1` |
| `com.sukisu.nova` | SukiSU Nova | 35189 / 7 | `729cd0bf26df94b45313d851194df7d82086ff8fd3f68b9f9a985500fe12e54f` |

The source patches and build manifests for the original five pairs live in
`backends/<id>/` in the linked RMGU 1.4.18 source tag. The UAPI 5 source is in
the linked 1.2.11 tag. RMGU is Apache-2.0 licensed;
the backend projects and embedded kernel modules carry their respective
upstream licenses. This fork includes the patched KernelSU-Next source diffs,
binaries, and hashes identified here.

These pinned pairs are limited to Samsung S26 Ultra family models with an
`android16` / Linux 6.12 / 4 KB kernel. Other devices use the installed manager's
`libksud.so` through the original DFRoot route. The selector shows KernelSU and KernelSU-Next
even if absent or incompatible, with their installed version and supported
versions. It disables the launch action until the selected manager is
compatible, and the runner rechecks immediately before invoking DirtyFrag.
The selected manager must understand the UAPI listed above. Switching backends
requires a full device reboot because a
different driver cannot replace one already loaded in the same boot.

The current [official KernelSU v3.3.2 release](https://github.com/tiann/KernelSU/releases/tag/v3.3.2)
has manager version code **32767**. Its `libkernelsu.so` returns manager UAPI
**7**, verified from the published APK (SHA-256
`6ec8cf9be90b88328e9298702b43be42c1d12f8843c34dddf8de6bee38115790`).
It matches this branch's KernelSU driver 32769 / UAPI 7.
The verified official CI manager 32772 is also accepted. The phone's existing
Samsung manager 32687 / UAPI 5 is rejected before root starts. Its different
signing key prevents an in-place official APK update; that manager and its
profiles are left untouched. KernelSU-Next 33763–33764 is accepted for the
bundled Next driver. Unknown future manager versions must be reviewed before
they are added to this allowlist.

The tagged KernelSU-Next v3.4.2 manager 33355 (including the official spoofed
APK) returns manager UAPI 5 and selects the separate 33390 driver/daemon pair.
The official CI manager 33764 and its spoofed artifact return UAPI 7 and select
the 33763 pair. Spoofed builds are identified by version and upstream signing
certificate, then passed to `ksud` using their actual package name. The Next
LKM accepts that name as a parameter and crowns only that signed manager.
The original `--package-name` option only restarted an app after loading; it
did not control the LKM's manager selection. The modified UAPI 7 pair selected
the standard 33764 manager while the spoofed 33355 manager remained installed
on the S26 Ultra. The modified UAPI 5 pair still needs an attended root test.

The recovery button and module recovery switch write
`/data/adb/modules/<id>/disable` on each real
module directory. It does not move or delete a module. Existing `disable`
files are preserved. Re-enable a module from its manager when the phone is
stable; the switch only applies during a subsequent DFRoot run.

KernelSU-Next is the initial manager selection when it is installed. SusFS is
on by default after root, and can be turned off in Settings. The button on the
main screen retries activation in the current boot. The included 2.4.0 module,
loader and status helper are unchanged from RMGU 1.4.18. Their source is
`backends/susfs/` in that tag and module source commit
`4ccc6e349c14e3116a0115950450b1a7d76ab545`. DFRoot asks its manager for
an `su` grant, checks that no SusFS ABI is already partly loaded, runs the
verified loader, and reads status again. The Material 3 action is greyed out
when the full status check confirms SusFS is active. Boot start remains
disabled by default. It records the kernel boot ID for an auto-root attempt;
the user must confirm a stable session in Settings. An unconfirmed reboot or
launch error disables the receiver before another auto-root attempt. This
guard does not use a fixed time interval. Android does not deliver shutdown
broadcasts to manifest receivers, and this phone does not expose boot reason
properties to the app UID, so ordinary unconfirmed reboots also stop auto
start. The UI supports English, Japanese, Korean, and Simplified Chinese.

Attended phone runs on SM-S948Q / BZK6 confirmed both KernelSU-Next and the
official KernelSU v3.3.2 manager with their respective bundled UAPI 7
drivers, standard module-disable markers, and SusFS 2.4.0. The separate
KernelSU-Next UAPI 5 pair (manager 33355, driver 33390) also reached UID 0
with SELinux Enforcing on SM-S948Q / BZK6 on 2026-12-19. Its modules were
disabled for the run and restored to their original marker state afterward.
See [the earlier test report](PHONE-TEST-2026-12-14.md). BakaSU, KowSU and SukiSU Nova
still need phone tests. Do not enable automatic start for an untested backend.
