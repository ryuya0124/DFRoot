package df.root;

import android.content.Context;

import java.io.File;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

/** One-click recovery using KernelSU's ordinary per-module disable marker. */
final class ModuleRecovery {
    private ModuleRecovery() {}

    static String disable(Context context) {
        Context de = context.createDeviceProtectedStorageContext();
        de.getSharedPreferences(ExploitRunner.PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean("disable_modules", true).commit();
        String script = "n=0; for m in /data/adb/modules/*; do " +
                "[ -d \"$m\" ] && [ ! -L \"$m\" ] || continue; " +
                "[ -f \"$m/disable\" ] || : > \"$m/disable\"; " +
                "[ -f \"$m/disable\" ] || exit 1; n=$((n+1)); " +
                "done; echo disabled=$n";
        try {
            File output = new File(context.getCacheDir(), "module-recovery.log");
            Process p = new ProcessBuilder("/system/bin/su", "-c", script)
                    .redirectErrorStream(true).redirectOutput(output).start();
            if (!p.waitFor(15, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                return context.getString(R.string.module_timeout) + "\n";
            }
            String result = new String(Files.readAllBytes(output.toPath())).trim();
            if (p.exitValue() != 0)
                return context.getString(R.string.module_current_failure, result) + "\n";
            int count = Integer.parseInt(result.substring("disabled=".length()));
            return context.getString(R.string.module_disabled_now, count) + "\n";
        } catch (Exception e) {
            return context.getString(R.string.module_next_launch, e.getMessage()) + "\n";
        }
    }
}
