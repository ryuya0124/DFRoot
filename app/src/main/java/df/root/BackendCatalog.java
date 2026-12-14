package df.root;

import android.content.pm.PackageManager;
import android.content.pm.PackageInfo;
import android.os.Build;
import java.io.File;


/** Pinned Galaxy pairs, with upstream manager-supplied daemons on other KMIs. */
final class BackendCatalog {
    private BackendCatalog() {}

    static final class ManagerStatus {
        final boolean installed;
        final boolean compatible;
        final long versionCode;
        final String versionName;
        ManagerStatus(boolean installed, boolean compatible, long versionCode, String versionName) {
            this.installed = installed;
            this.compatible = compatible;
            this.versionCode = versionCode;
            this.versionName = versionName;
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
            case "org.bakasu.bakasu": return "backends/resukisu.ksud";
            case "com.kowx712.supermanager": return "backends/kowsu.ksud";
            case "com.sukisu.nova": return "backends/sukisu.ksud";
            default: return null;
        }
    }

    static String daemonSha256(String packageName) {
        switch (packageName) {
            case "me.weishu.kernelsu": return "ab76887f0e45cf68ed886897950493fad6a131693820eec55f6c58ebc355fe95";
            case "com.rifsxd.ksunext": return "fa15ff4226cf972396810f7d2d949c817b9dc459e2cf12793cc7a161c0f58c59";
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
            case "com.rifsxd.ksunext": return "33763–33764";
            default: return requiredManagerVersion(packageName) + "+";
        }
    }

    static boolean compatibleVersion(String packageName, long version) {
        switch (packageName) {
            // The official v3.3.2 release APK (32767) embeds manager UAPI 7.
            // 32772 is the matching official CI manager; older Samsung builds use UAPI 5.
            case "me.weishu.kernelsu": return version == 32767 || version == 32772;
            case "com.rifsxd.ksunext": return version >= 33763 && version <= 33764;
            default: return assetFor(packageName) != null &&
                    version >= requiredManagerVersion(packageName);
        }
    }

    static ManagerStatus inspect(PackageManager pm, String packageName) {
        try {
            PackageInfo app = pm.getPackageInfo(packageName, 0);
            long version = app.getLongVersionCode();
            boolean compatible = pinnedRoute()
                    ? assetFor(packageName) != null && compatibleVersion(packageName, version)
                    : version > 0 && hasManagerDaemon(pm.getApplicationInfo(packageName, 0));
            return new ManagerStatus(true, compatible, version,
                    app.versionName == null ? "" : app.versionName);
        } catch (PackageManager.NameNotFoundException e) {
            return new ManagerStatus(false, false, 0, "");
        }
    }

}
