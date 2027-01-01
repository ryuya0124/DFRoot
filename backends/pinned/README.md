# KernelSU-Next manager selection

The historical `next-uapi*-manager-selection.patch` files modify the KernelSU-Next
LKM to accept `manager_pkg=<installed package>` when it is inserted. The
package must still pass the upstream APK signature check. The two
`next-uapi*-late-load.patch` files pass DFRoot's selected package to the LKM
inside `ksud late-load`, after the daemon has been staged and before KernelSU
changes the process security context. This order preserves the original
late-load installation sequence.

| UAPI | KernelSU-Next source | Samsung patch | LKM SHA-256 | `ksud` SHA-256 |
| --- | --- | --- | --- | --- |
| 7 / 3.5.0 | [`11c5ff88ed5da6dde1ffef055335352a37c36ae6`](https://github.com/KernelSU-Next/KernelSU-Next/releases/tag/v3.5.0) | [`next-350-samsung.patch`](next-350-samsung.patch), adapted from [RMGU `samsung-compat-33769.patch`](https://github.com/xorpix/Root-My-Galaxy-Ultra/blob/1.5.7/backends/kernelsu-next/samsung-compat-33769.patch) | `7c718ff750d7e3b840bef8006fc3e991cc4fa0bcaab0196077e6ea4b6728a443` | `fda7aeee8b3247140191538c35105dea1a151ed232ffd11ede8f03899eae5a78` |
| 7 (historical) | `233dc619bd3af48e7007864228655d8cbe3f6458` | [RMGU 1.4.18 `samsung-compat-33763.patch`](https://github.com/xorpix/Root-My-Galaxy-Ultra/blob/1.4.18/backends/kernelsu-next/samsung-compat-33763.patch) | `00bb883da8bc89c91ac700c6a7054100571f88ad7d9012b59cf8f9115ff707e1` | `ba2b3e8ba56911ee1a93c695fd95695d70502ec5b8af325c146de4d10909f74e` |
| 5 (historical) | `204f007164905395e280e9290cc7774f57af8c61` | [RMGU 1.2.11 `samsung-compat-33390.patch`](https://github.com/xorpix/Root-My-Galaxy-Ultra/blob/1.2.11/backends/kernelsu-next/samsung-compat-33390.patch) | `347cb04f3478d9a078ded6abfa9fb20113b9cf09a49ebf00e6ea37440b099f7f` | `a0e33f2a6f0710781f40925f3d2fdb16f5e515523242a96c41cd8aca95224425` |

Only the 3.5.0 Next pair is packed in the APK. To reproduce a historical pair,
check out the indicated source commit and apply its
Samsung patch, then apply the two corresponding patches in this directory.
Build `kernel/kernelsu.ko` using
`ghcr.io/ylarod/ddk-min:android16-6.12-20260828` with `CONFIG_KSU=m`,
`CONFIG_KSU_SAMSUNG_KDP=y`, `CONFIG_KSU_SAMSUNG_RKP=y`, and
`CONFIG_KSU_SAMSUNG_DEFEX=y`; strip it with `llvm-strip -d`. Copy it to
`userspace/ksud/bin/aarch64/android16-6.12_kernelsu.ko`, then build `ksud`
for `aarch64-linux-android` with the Android NDK. The local build used Rust
1.90.0 and NDK 28.2.13676358. The original sources and Samsung patches are
credited to KernelSU-Next and Root My Galaxy Ultra.

For the 3.5.0 pair, apply `next-350-samsung.patch` directly to the v3.5.0
source. It includes the Samsung KDP/RKP/DEFEX adaptation, selected manager
package parameter, and late-load daemon staging order. It was built with the
same DDK image, Rust 1.101.0, and Android NDK 29.0.13113456. The LKM reports
driver 33808 / UAPI 7. The patch passes `git apply --check` against the
unmodified tag; the LKM, daemon, and APK compile. On 2027-01-02, the spoofed
3.5.0 manager (33808) reached UID 0 with SELinux Enforcing on SM-S948Q/BZK6
through DFRoot. Manager versions 3.5.0 and newer (code 33808+) select this
pinned 33808 pair; compatibility with later releases is unverified. This pair uses the external
[`susfs4ksu-for-lkm` v2.4.0-r9](https://github.com/inforcqb/susfs4ksu-for-lkm/releases/tag/v2.4.0-r9)
module, without auto-loading the legacy bundled SuSFS.

The standard Next 33764 manager was previously verified as the active UAPI 7 manager on
SM-S948Q/BZK6 after one DFRoot tap while the spoofed 33355 manager was also
installed. See [the phone test](../../docs/PHONE-TEST-2026-12-20.md). The
modified UAPI 5 pair is retained as a historical build artifact and is no
longer shipped or selectable.
