package df.root;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

/** KernelSU-Next 3.5.0 and later use a separate SuSFS module. */
final class ExternalSusfs {
    static final String RELEASE =
            "https://github.com/inforcqb/susfs4ksu-for-lkm/releases/tag/v2.4.0-r9";

    private ExternalSusfs() {}

    static boolean selected(Context context) {
        if (!BackendCatalog.galaxyKernel()) return false;
        String selected = context.createDeviceProtectedStorageContext()
                .getSharedPreferences(ExploitRunner.PREFS_NAME, Context.MODE_PRIVATE)
                .getString(ExploitRunner.PREF_SU_MANAGER, "com.rifsxd.ksunext");
        BackendCatalog.ManagerStatus manager = BackendCatalog.inspect(
                context.getPackageManager(), selected);
        return manager.compatible && manager.versionCode >= 33808 &&
                "com.rifsxd.ksunext".equals(manager.backendPackage);
    }

    static void open(Context context) {
        context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(RELEASE)));
    }
}
