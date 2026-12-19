package df.root;

import android.content.pm.PackageManager;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Build;
import java.io.File;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;


/** Pinned Galaxy pairs, with upstream manager-supplied daemons on other KMIs. */
final class BackendCatalog {
    private BackendCatalog() {}
    private static final String NEXT_PACKAGE = "com.rifsxd.ksunext";
    private static final String NEXT_UAPI5 = "com.rifsxd.ksunext#uapi5";
    private static final String NEXT_SIGNER_SHA256 =
            "79e590113c4c4c0c222978e413a5faa801666957b1212a328e46c00c69821bf7";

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
        String kernel = System.getProperty("os.version", "");
        return Build.MANUFACTURER.equalsIgnoreCase("samsung") &&
                Build.MODEL.matches("(?i)SM-S948[A-Z0-9]{1,2}(/DS)?|SC-53G|SCG37") &&
                kernel.matches("6\\.12\\.[0-9]+-android16-.*-4k");
    }

    static String assetFor(String packageName) {
        if (!galaxyKernel()) return null;
        switch (packageName) {
            case "me.weishu.kernelsu": return "backends/kernelsu.ksud";
            case "com.rifsxd.ksunext": return "backends/kernelsu-next.ksud";
            case NEXT_UAPI5: return "backends/kernelsu-next-uapi5.ksud";
            case "org.bakasu.bakasu": return "backends/resukisu.ksud";
            case "com.kowx712.supermanager": return "backends/kowsu.ksud";
            case "com.sukisu.nova": return "backends/sukisu.ksud";
            default: return null;
        }
    }

    static String daemonSha256(String packageName) {
        switch (packageName) {
            case "me.weishu.kernelsu": return "ab76887f0e45cf68ed886897950493fad6a131693820eec55f6c58ebc355fe95";
            case "com.rifsxd.ksunext": return "ba2b3e8ba56911ee1a93c695fd95695d70502ec5b8af325c146de4d10909f74e";
            case NEXT_UAPI5: return "a0e33f2a6f0710781f40925f3d2fdb16f5e515523242a96c41cd8aca95224425";
            case "org.bakasu.bakasu": return "6c8a29e28d1826323580995c49d617579fcf18a99e072b99c9006404645a0698";
            case "com.kowx712.supermanager": return "0983ceea1ae3f7bf69be10919eba8db10e5e72433acbf56275c69df45f25f9a1";
            case "com.sukisu.nova": return "729cd0bf26df94b45313d851194df7d82086ff8fd3f68b9f9a985500fe12e54f";
            default: return null;
        }
    }

    static boolean pinnedRoute() { return galaxyKernel(); }

    static boolean hasManagerDaemon(android.content.pm.ApplicationInfo app) {
        return app.nativeLibraryDir != null &&
                new File(app.nativeLibraryDir, "libksud.so").isFile();
    }

    static long requiredManagerVersion(String packageName) {
        switch (packageName) {
            case "me.weishu.kernelsu": return 32767;
            case "com.rifsxd.ksunext": return 33763;
            case NEXT_UAPI5: return 33355;
            case "org.bakasu.bakasu": return 35308;
            case "com.kowx712.supermanager": return 32797;
            case "com.sukisu.nova": return 35189;
            default: return Long.MAX_VALUE;
        }
    }

    static int requiredUapi(String packageName) {
        if (packageName.equals(NEXT_UAPI5)) return 5;
        return packageName.equals("org.bakasu.bakasu") ? 6 : 7;
    }

    static String supportedVersions(String packageName) {
        switch (packageName) {
            case "me.weishu.kernelsu": return "32767 / 32772";
            case "com.rifsxd.ksunext": return "33355 (UAPI 5) / 33763–33764 (UAPI 7)";
            case NEXT_UAPI5: return "33355 (manager UAPI 5)";
            default: return requiredManagerVersion(packageName) + "+";
        }
    }

    static boolean compatibleVersion(String packageName, long version) {
        switch (packageName) {
            // The official v3.3.2 release APK (32767) embeds manager UAPI 7.
            // 32772 is the matching official CI manager; older Samsung builds use UAPI 5.
            case "me.weishu.kernelsu": return version == 32767 || version == 32772;
            case "com.rifsxd.ksunext": return version >= 33763 && version <= 33764;
            case NEXT_UAPI5: return version == 33355;
            default: return assetFor(packageName) != null &&
                    version >= requiredManagerVersion(packageName);
        }
    }

    static boolean compatibleSpoofedNextVersion(long version) {
        return version == 33355 || version == 33763 || version == 33764;
    }

    static ManagerStatus inspect(PackageManager pm, String packageName) {
        try {
            PackageInfo app = pm.getPackageInfo(packageName, 0);
            long version = app.getLongVersionCode();
            if (!NEXT_PACKAGE.equals(packageName) && app.versionName != null
                    && app.versionName.endsWith("-spoofed")
                    && (version == 33355 || version == 33763 || version == 33764)) {
                app = pm.getPackageInfo(packageName,
                        PackageManager.GET_SIGNING_CERTIFICATES);
            }
            boolean spoofed = !NEXT_PACKAGE.equals(packageName) && isSpoofedNext(app);
            String backend = spoofed || NEXT_PACKAGE.equals(packageName)
                    ? (version == 33355 ? NEXT_UAPI5 : NEXT_PACKAGE)
                    : assetFor(packageName) != null ? packageName : null;
            boolean compatible = pinnedRoute()
                    ? backend != null && compatibleVersion(backend, version)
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
        boolean reviewedRelease = code == 33355 && name.equals("v3.4.2-spoofed");
        boolean reviewedCi = (code == 33763 || code == 33764)
                && name.startsWith("v3.4.2-");
        if (!reviewedRelease && !reviewedCi) return false;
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
