package df.root;

import android.content.pm.ApplicationInfo;
import android.os.Build;


/** Exact manager/daemon pairs built for the Galaxy android16-6.12 kernel. */
final class BackendCatalog {
    private BackendCatalog() {}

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

    static boolean available(ApplicationInfo app) {
        return assetFor(app.packageName) != null;
    }
}
