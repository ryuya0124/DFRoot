package df.root;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
import android.util.Log;

import java.io.File;

public class BootReceiver extends BroadcastReceiver implements IReporter {
    private static final String TAG = "dfroot";

    @Override
    public void report(String msg) {
        Log.i(TAG, msg.trim());
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        if (!BootGuard.begin(context)) return;
        if (new File("/dev/df").exists()) {
            Log.i(TAG, "boot: already hooked, skipping");
            BootGuard.stop(context, "root was already active before auto start");
            return;
        }
        Log.i(TAG, "boot: " + intent.getAction());
        final Context deCtx = context.createDeviceProtectedStorageContext();
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "dfroot:boot");
        wl.acquire(120_000L);
        new Thread(() -> {
            try {
                int rc = ExploitRunner.run(deCtx, this);
                Log.i(TAG, "boot: exploit rc=" + rc);
                if (rc != 0) {
                    BootGuard.stop(context, "root launch returned " + rc);
                    return;
                }
                if (SusfsSupport.supported() && !ExternalSusfs.selected(context) &&
                        deCtx.getSharedPreferences(ExploitRunner.PREFS_NAME,
                                Context.MODE_PRIVATE).getBoolean("susfs_enabled", true)) {
                    try { Log.i(TAG, "boot: " + SusfsSupport.activate(context)); }
                    catch (Exception e) { Log.w(TAG, "boot: SusFS activation failed", e); }
                }
            } catch (Exception e) {
                Log.e(TAG, "boot: exploit exception", e);
                BootGuard.stop(context, "root launch threw " + e.getClass().getSimpleName());
            } finally {
                wl.release();
            }
        }, "dfroot-boot").start();
    }
}
