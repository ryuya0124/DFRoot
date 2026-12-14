# Development and release notes

The user-facing guides are [README.md](../README.md) and [README.en.md](../README.en.md). This fork starts from upstream DFRoot `7a6513a`; the bundled backend binaries come from the pinned Root My Galaxy Ultra 1.4.18 source tag. [GALAXY-BACKENDS.md](GALAXY-BACKENDS.md) records versions, hashes, UAPI and source locations. [PHONE-TEST-2026-12-14.md](PHONE-TEST-2026-12-14.md) separates device tests from untested paths.

## Build

The CI workflow builds all eight upstream KMIs, places the modules in `app/src/main/jni/ko/`, and runs Gradle. Locally, `make` performs the same LKM builds through Podman and creates a local signing keystore if needed. To build after all LKMs have been staged:

```sh
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

For a release variant, provide a local, ignored `signing.properties` with `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`, then run `./gradlew :app:assembleRelease`. Keep the keystore outside the repository. The signing certificate must be compared with the previous APK before promising an in-place update. A tag beginning with `v` triggers the upstream workflow's automatic release path and requires the four GitHub signing secrets.

The 4.7-galaxy.3 phone build used certificate SHA-256 `18014a67e709e973c8723ec4a6cd5ed079cb1fd29436f2c0fbd657f46e3c010b`. CI debug artifacts can have a different signing certificate and must not be presented as an in-place update to that build.

## APK size and pinned backend archive

The release variant already uses R8 code shrinking, resource shrinking, one `arm64-v8a` ABI, and compressed native libraries. The five S26 pinned daemons dominated the APK. Their original bytes remain in `backends/pinned/`; the APK contains one solid XZ archive at `app/src/main/assets/backends.tar.xz`. To regenerate it after changing a pinned daemon, update its hashes in `tools/pack-backends.go` and `BackendCatalog.java`, then run `go run ./tools/pack-backends.go` from the repository root. Go and `xz` are build-time tools only; the archive is committed, so Android builds need neither.

At runtime, [XZ for Java 1.13](https://tukaani.org/xz/java.html) streams the archive with a 128 MiB decoder limit. DFRoot extracts the selected daemon to a temporary file, checks its SHA-256 against the pinned value, and then replaces the staged daemon. The unit test decodes every entry and compares it byte-for-byte with the original. The generic manager-supplied `libksud.so` route does not read this archive. XZ for Java 1.13 uses the 0BSD license.

Release APK size changed from 17,398,721 bytes in 4.7-fork.4 to 7,924,494 bytes in 4.7-fork.5. No backend, KMI, language, or SusFS payload was removed.

## Root chain

DFRoot's DirtyFrag primitive writes selected page-cache blocks via the kernel's AES-CBC ESP handling and `splice()`. A helper is staged into `crash_dump64`; the matching KMI module image is staged into a vendor-labeled target; shellcode in `libc++.so` is triggered from init and loads the kernel module. The module adjusts the runtime policy required for the temporary root daemon, and the bootstrap launches the selected daemon. The page-cache hooks are restored during cleanup. The S26 Ultra route stages its pinned daemon/driver pair; all other supported KMIs stage the selected manager's `libksud.so` as upstream does. The latter route has no phone validation in this fork.

The manager package and version are rechecked just before invoking the exploit. KernelSU v3.3.2 manager code 32767 was checked from its published APK: its native `getManagerUAPIVersion()` returns 7. The phone's previous Samsung manager 32687 used UAPI 5 and was rejected. The ordinary module recovery path only creates `/data/adb/modules/<id>/disable` files.

## Boot guard

Automatic root is off by default. Before an automatic attempt, the app commits a pending marker and the current `/proc/sys/kernel/random/boot_id` to device-protected preferences. The user clears the marker by confirming a stable session in Settings. A different boot ID with an uncleared marker, an unavailable boot ID, or a launch error disables the boot receiver. Duplicate `BOOT_COMPLETED` broadcasts in one boot do not start a second attempt. A genuine kernel-panic test was not performed; the guard decision paths have unit tests. This design also disables automatic root after an ordinary reboot when the prior session was not confirmed.

The app cannot rely on a manifest `ACTION_SHUTDOWN` receiver on Android 9 and newer, and the tested Galaxy does not expose boot-reason properties to the app UID. Those signals are intentionally not used to declare a session safe.
