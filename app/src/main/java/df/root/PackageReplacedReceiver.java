package df.root;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/** Keep TimerRoot's shared DFRoot bootstrap current without running root. */
public final class PackageReplacedReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction())) return;
        try {
            ExploitRunner.prepareBootstrap(context.createDeviceProtectedStorageContext());
            Log.i("dfroot", "bootstrap refreshed after package update");
        } catch (Exception e) {
            Log.e("dfroot", "bootstrap refresh failed", e);
        }
    }
}
