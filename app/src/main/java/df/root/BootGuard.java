package df.root;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.util.Log;

import java.nio.file.Files;
import java.nio.file.Path;

/** Fail-closed protection for an automatic root attempt across full boots. */
final class BootGuard {
    private static final String TAG = "dfroot";
    private static final String PENDING = "boot_guard_pending";
    private static final String BOOT_ID = "boot_guard_boot_id";
    private static final String STOPPED = "boot_guard_stopped";
    enum Decision { START, SKIP, STOP }

    private BootGuard() {}

    private static SharedPreferences prefs(Context context) {
        return context.createDeviceProtectedStorageContext()
                .getSharedPreferences(ExploitRunner.PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static String currentBootId() {
        try { return Files.readString(Path.of("/proc/sys/kernel/random/boot_id")).trim(); }
        catch (Exception e) { return ""; }
    }

    static boolean stopped(Context context) {
        return prefs(context).getBoolean(STOPPED, false);
    }

    static boolean needsConfirmation(Context context) {
        SharedPreferences p = prefs(context);
        return p.getBoolean(PENDING, false) &&
                currentBootId().equals(p.getString(BOOT_ID, ""));
    }

    static boolean confirmHealthy(Context context) {
        if (!needsConfirmation(context) || !new java.io.File("/dev/df").exists())
            return false;
        return prefs(context).edit().putBoolean(PENDING, false).commit();
    }

    static void manualChange(Context context, boolean enabled) {
        SharedPreferences.Editor edit = prefs(context).edit()
                .putBoolean(PENDING, false).remove(BOOT_ID);
        if (enabled) edit.putBoolean(STOPPED, false);
        edit.commit();
        setReceiver(context, enabled);
    }

    private static void setReceiver(Context context, boolean enabled) {
        context.getPackageManager().setComponentEnabledSetting(
                new ComponentName(context, BootReceiver.class),
                enabled ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED :
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP);
    }

    static void stop(Context context, String reason) {
        prefs(context).edit().putBoolean(PENDING, false)
                .putBoolean(STOPPED, true).commit();
        setReceiver(context, false);
        Log.e(TAG, "boot guard stopped auto start: " + reason);
    }

    static Decision decide(String current, String previous, boolean pending, boolean stopped) {
        if (current.isEmpty()) return Decision.STOP;
        if (current.equals(previous)) return Decision.SKIP;
        if (pending) return Decision.STOP;
        return stopped ? Decision.SKIP : Decision.START;
    }

    /** Returns false for duplicate delivery or after an unclean prior reboot. */
    static boolean begin(Context context) {
        SharedPreferences p = prefs(context);
        String current = currentBootId();
        String previous = p.getString(BOOT_ID, "");
        Decision decision = decide(current, previous, p.getBoolean(PENDING, false),
                p.getBoolean(STOPPED, false));
        if (decision == Decision.SKIP) return false;
        if (decision == Decision.STOP) {
            stop(context, current.isEmpty() ? "boot ID unavailable" :
                    "previous automatic root boot was not confirmed");
            return false;
        }
        if (!p.edit().putString(BOOT_ID, current).putBoolean(PENDING, true).commit()) {
            stop(context, "could not persist attempt marker");
            return false;
        }
        return true;
    }

}
