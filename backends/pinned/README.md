# KernelSU-Next manager selection

The two `next-uapi*-manager-selection.patch` files modify the KernelSU-Next
LKM to accept `manager_pkg=<installed package>` when it is inserted. The
package must still pass the upstream APK signature check. The two
`next-uapi*-late-load.patch` files pass DFRoot's selected package to the LKM
inside `ksud late-load`, after the daemon has been staged and before KernelSU
changes the process security context. This order preserves the original
late-load installation sequence.

| UAPI | KernelSU-Next source | Samsung patch | LKM SHA-256 | `ksud` SHA-256 |
| --- | --- | --- | --- | --- |
| 7 | `233dc619bd3af48e7007864228655d8cbe3f6458` | [RMGU 1.4.18 `samsung-compat-33763.patch`](https://github.com/xorpix/Root-My-Galaxy-Ultra/blob/1.4.18/backends/kernelsu-next/samsung-compat-33763.patch) | `00bb883da8bc89c91ac700c6a7054100571f88ad7d9012b59cf8f9115ff707e1` | `ba2b3e8ba56911ee1a93c695fd95695d70502ec5b8af325c146de4d10909f74e` |
| 5 | `204f007164905395e280e9290cc7774f57af8c61` | [RMGU 1.2.11 `samsung-compat-33390.patch`](https://github.com/xorpix/Root-My-Galaxy-Ultra/blob/1.2.11/backends/kernelsu-next/samsung-compat-33390.patch) | `347cb04f3478d9a078ded6abfa9fb20113b9cf09a49ebf00e6ea37440b099f7f` | `a0e33f2a6f0710781f40925f3d2fdb16f5e515523242a96c41cd8aca95224425` |

To reproduce either pair, check out the indicated source commit and apply its
Samsung patch, then apply the two corresponding patches in this directory.
Build `kernel/kernelsu.ko` using
`ghcr.io/ylarod/ddk-min:android16-6.12-20260828` with `CONFIG_KSU=m`,
`CONFIG_KSU_SAMSUNG_KDP=y`, `CONFIG_KSU_SAMSUNG_RKP=y`, and
`CONFIG_KSU_SAMSUNG_DEFEX=y`; strip it with `llvm-strip -d`. Copy it to
`userspace/ksud/bin/aarch64/android16-6.12_kernelsu.ko`, then build `ksud`
for `aarch64-linux-android` with the Android NDK. The local build used Rust
1.90.0 and NDK 28.2.13676358. The original sources and Samsung patches are
credited to KernelSU-Next and Root My Galaxy Ultra.

The standard Next 33764 manager was verified as the active UAPI 7 manager on
SM-S948Q/BZK6 after one DFRoot tap while the spoofed 33355 manager was also
installed. See [the phone test](../../docs/PHONE-TEST-2026-12-20.md). The
modified UAPI 5 pair has been built and packed, but its manager selection has
not yet been exercised on the phone.
