package df.root;

import android.content.pm.PackageManager;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Build;
import android.system.Os;
import android.system.OsConstants;
import java.io.File;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/** Pinned Galaxy pairs, with upstream manager-supplied daemons on other KMIs. */
final class BackendCatalog {
    private BackendCatalog() {}
    private static final String NEXT_PACKAGE = "com.rifsxd.ksunext";
    private static final String NEXT_SIGNER_SHA256 =
            "79e590113c4c4c0c222978e413a5faa801666957b1212a328e46c00c69821bf7";
    private static final Pattern NEXT_VERSION =
            Pattern.compile("^v?(\\d+)\\.(\\d+)\\.(\\d+)(?:[-+].*)?$");

    static final class ManagerStatus {
        final boolean installed;
        final boolean compatible;
        final long versionCode;
        final String versionName;
        final String backendPackage;
        final boolean spoofed;
        ManagerStatus(boolean installed, boolean compatible, long versionCode,
                      String versionName, String backendPackage, boolean spoofed) {
            this.installed = installed;
            this.compatible = compatible;
            this.versionCode = versionCode;
            this.versionName = versionName;
            this.backendPackage = backendPackage;
            this.spoofed = spoofed;
        }
    }

    static boolean galaxyKernel() {
        long pageSize;
        try { pageSize = Os.sysconf(OsConstants._SC_PAGESIZE); }
        catch (Exception unknown) { return false; }
        return samsungPinnedCandidate(Build.MANUFACTURER,
                System.getProperty("os.version", ""),
                Build.SUPPORTED_ABIS.length == 0 ? "" : Build.SUPPORTED_ABIS[0],
                Build.VERSION.SDK_INT, pageSize);
    }

    static boolean samsungPinnedCandidate(String manufacturer, String kernel,
                                          String abi, int sdk, long pageSize) {
        return "samsung".equalsIgnoreCase(manufacturer) &&
                "arm64-v8a".equals(abi) && sdk >= 36 && pageSize == 4096 &&
                kernel.matches("6\\.12\\.[0-9]+-android16-.*-4k");
    }

    static boolean phoneVerifiedBuild() {
        return galaxyKernel() && "SM-S948Q".equals(Build.MODEL) &&
                "S948QOPS1BZK6".equals(Build.VERSION.INCREMENTAL) &&
                "6.12.69-android16-6-p342046c-abogkiS948QOPS1BZK6-4k"
                        .equals(System.getProperty("os.version", ""));
    }

    static String assetFor(String packageName) {
        if (!galaxyKernel()) return null;
        switch (packageName) {
            case "me.weishu.kernelsu": return "backends/kernelsu.ksud";
            case "com.rifsxd.ksunext": return "backends/kernelsu-next-350.ksud";
            case "org.bakasu.bakasu": return "backends/resukisu.ksud";
            case "com.kowx712.supermanager": return "backends/kowsu.ksud";
            case "com.sukisu.nova": return "backends/sukisu.ksud";
            default: return null;
        }
    }

    static String assetFor(String packageName, long managerVersion) {
        return assetFor(packageName);
    }

    static String daemonSha256(String packageName) {
        switch (packageName) {
            case "me.weishu.kernelsu": return "ab76887f0e45cf68ed886897950493fad6a131693820eec55f6c58ebc355fe95";
            case "com.rifsxd.ksunext": return "fda7aeee8b3247140191538c35105dea1a151ed232ffd11ede8f03899eae5a78";
            case "org.bakasu.bakasu": return "6c8a29e28d1826323580995c49d617579fcf18a99e072b99c9006404645a0698";
            case "com.kowx712.supermanager": return "0983ceea1ae3f7bf69be10919eba8db10e5e72433acbf56275c69df45f25f9a1";
            case "com.sukisu.nova": return "729cd0bf26df94b45313d851194df7d82086ff8fd3f68b9f9a985500fe12e54f";
            default: return null;
        }
    }

    static String daemonSha256(String packageName, long managerVersion) {
        return daemonSha256(packageName);
    }

    static boolean pinnedRoute() { return galaxyKernel(); }

    static boolean hasManagerDaemon(android.content.pm.ApplicationInfo app) {
        return app.nativeLibraryDir != null &&
                new File(app.nativeLibraryDir, "libksud.so").isFile();
    }

    static long requiredManagerVersion(String packageName) {
        switch (packageName) {
            case "me.weishu.kernelsu": return 32767;
            case "com.rifsxd.ksunext": return 33808;
            case "org.bakasu.bakasu": return 35308;
            case "com.kowx712.supermanager": return 32797;
            case "com.sukisu.nova": return 35189;
            default: return Long.MAX_VALUE;
        }
    }

    static int requiredUapi(String packageName) {
        return packageName.equals("org.bakasu.bakasu") ? 6 : 7;
    }

    static String supportedVersions(String packageName) {
        switch (packageName) {
            case "me.weishu.kernelsu": return "32767 / 32772";
            case "com.rifsxd.ksunext": return "33808+ (v3.5.0+, UAPI 7)";
            default: return requiredManagerVersion(packageName) + "+";
        }
    }

    static boolean compatibleVersion(String packageName, long version) {
        switch (packageName) {
            // The official v3.3.2 release APK (32767) embeds manager UAPI 7.
            // 32772 is the matching official CI manager; older Samsung builds use UAPI 5.
            case "me.weishu.kernelsu": return version == 32767 || version == 32772;
            case "com.rifsxd.ksunext": return version >= 33808;
            default: return assetFor(packageName) != null &&
                    version >= requiredManagerVersion(packageName);
        }
    }

    static boolean compatibleSpoofedNextVersion(long version) {
        return version >= 33808;
    }

    static boolean nextVersionAtLeast350(String name) {
        if (name == null) return false;
        Matcher match = NEXT_VERSION.matcher(name);
        if (!match.matches()) return false;
        try {
            int major = Integer.parseInt(match.group(1));
            int minor = Integer.parseInt(match.group(2));
            return major > 3 || major == 3 && (minor > 5 ||
                    minor == 5 && Integer.parseInt(match.group(3)) >= 0);
        } catch (NumberFormatException invalid) {
            return false;
        }
    }

    static ManagerStatus inspect(PackageManager pm, String packageName) {
        try {
            PackageInfo app = pm.getPackageInfo(packageName, 0);
            long version = app.getLongVersionCode();
            if (!NEXT_PACKAGE.equals(packageName) && app.versionName != null
                    && app.versionName.endsWith("-spoofed")
                    && compatibleSpoofedNextVersion(version)) {
                app = pm.getPackageInfo(packageName,
                        PackageManager.GET_SIGNING_CERTIFICATES);
            }
            boolean spoofed = !NEXT_PACKAGE.equals(packageName) && isSpoofedNext(app);
            String backend = spoofed || NEXT_PACKAGE.equals(packageName)
                    ? NEXT_PACKAGE
                    : assetFor(packageName) != null ? packageName : null;
            boolean compatible = pinnedRoute()
                    ? backend != null && compatibleVersion(backend, version)
                            && (!NEXT_PACKAGE.equals(backend) ||
                                    nextVersionAtLeast350(app.versionName))
                    : version > 0 && hasManagerDaemon(pm.getApplicationInfo(packageName, 0));
            return new ManagerStatus(true, compatible, version,
                    app.versionName == null ? "" : app.versionName, backend, spoofed);
        } catch (PackageManager.NameNotFoundException e) {
            return new ManagerStatus(false, false, 0, "", null, false);
        }
    }

    private static boolean isSpoofedNext(PackageInfo app) {
        String name = app.versionName;
        long code = app.getLongVersionCode();
        if (name == null || !name.endsWith("-spoofed")) return false;
        if (code < 33808 || !nextVersionAtLeast350(name)) return false;
        SigningInfo signing = app.signingInfo;
        if (signing == null || signing.hasMultipleSigners()) return false;
        Signature[] signers = signing.getApkContentsSigners();
        if (signers == null || signers.length != 1) return false;
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(signers[0].toByteArray());
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) hex.append(String.format(java.util.Locale.ROOT,
                    "%02x", b & 0xff));
            return NEXT_SIGNER_SHA256.equals(hex.toString());
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

}
