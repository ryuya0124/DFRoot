package df.root;

import android.content.Context;
import android.os.Build;

import org.json.JSONObject;
import org.json.JSONArray;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/** Explicit, boot-local SusFS activation for the S26 Ultra / android16-6.12. */
final class SusfsSupport {
    private static final String MODULE_HASH = "214599271eae4c6151ab13ddd4ea46b8608b1cb976082596e460e4676e09b728";
    // AGP strips native symbols in release APKs. Verify the bytes Android installs.
    private static final String LOADER_HASH = "8f3e9a1726613e48dfbbba61610a71a3da3cfbc3a8a5dd74013e748ffe7e104b";
    private static final String STATUS_HASH = "e630f8a2aad9d028c0575a75e238f3aea44be3e4e0312cdc5176679b4e8b9ae3";

    private SusfsSupport() {}

    static boolean supported() {
        String kernel = System.getProperty("os.version", "");
        return Build.MANUFACTURER.equalsIgnoreCase("samsung") &&
                Build.MODEL.matches("(?i)SM-S948[A-Z0-9]{1,2}(/DS)?|SC-53G|SCG37") &&
                kernel.matches("6\\.12\\.[0-9]+-android16-.*-4k");
    }

    private static String sha256(byte[] data) throws Exception {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(data);
        StringBuilder result = new StringBuilder();
        for (byte b : hash) result.append(String.format("%02x", b));
        return result.toString();
    }

    private static File checked(File file, String expected) throws Exception {
        if (!file.isFile() || !sha256(Files.readAllBytes(file.toPath())).equals(expected))
            throw new IllegalStateException("Bundle integrity check failed: " + file.getName());
        return file;
    }

    private static final class Reply {
        final int exit;
        final String output;
        Reply(int exit, String output) { this.exit = exit; this.output = output; }
    }

    private static Reply rootCommand(Context ctx, String command, int seconds) throws Exception {
        File log = new File(ctx.getCacheDir(), "susfs-command.log");
        Process p;
        try {
            p = new ProcessBuilder("/system/bin/su", "-c", command)
                    .redirectErrorStream(true).redirectOutput(log).start();
        } catch (java.io.IOException missing) {
            throw new IllegalStateException(ctx.getString(R.string.grant_needed), missing);
        }
        if (!p.waitFor(seconds, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            throw new IllegalStateException("SusFS command timed out; check status after reboot");
        }
        String output = new String(Files.readAllBytes(log.toPath()));
        return new Reply(p.exitValue(), output);
    }

    private static JSONObject status(Context ctx, File tool) throws Exception {
        Reply reply = rootCommand(ctx, tool.getAbsolutePath(), 15);
        String json = null;
        for (String line : reply.output.split("\\n"))
            if (line.trim().startsWith("{")) json = line.trim();
        if (json == null) throw new IllegalStateException("SusFS status unavailable: " + reply.output);
        JSONObject data = new JSONObject(json);
        if (data.getInt("schema") != 1) throw new IllegalStateException("Unknown SusFS status schema");
        return data;
    }

    private static boolean active(JSONObject data) throws Exception {
        if (!data.getBoolean("available")) return false;
        JSONObject queries = data.getJSONObject("queries");
        for (String key : new String[]{"version", "variant", "features"}) {
            JSONObject query = queries.getJSONObject(key);
            if (!query.getBoolean("terminated") || query.getLong("syscall") != 0 ||
                    query.getInt("error") != 0) return false;
        }
        if (!data.getString("version").matches("v?2\\.\\d+\\.\\d+") ||
                data.getString("variant").isEmpty()) return false;
        JSONArray array = data.getJSONArray("features");
        Set<String> features = new HashSet<>();
        for (int i = 0; i < array.length(); i++) features.add(array.getString(i));
        for (String required : new String[]{"CONFIG_KSU_SUSFS_SUS_PATH",
                "CONFIG_KSU_SUSFS_SUS_MOUNT", "CONFIG_KSU_SUSFS_SUS_KSTAT",
                "CONFIG_KSU_SUSFS_SPOOF_UNAME", "CONFIG_KSU_SUSFS_ENABLE_LOG",
                "CONFIG_KSU_SUSFS_HIDE_KSU_SUSFS_SYMBOLS",
                "CONFIG_KSU_SUSFS_SPOOF_CMDLINE_OR_BOOTCONFIG",
                "CONFIG_KSU_SUSFS_OPEN_REDIRECT", "CONFIG_KSU_SUSFS_SUS_MAP"})
            if (!features.contains(required)) return false;
        return true;
    }

    static boolean isActive(Context ctx) {
        if (!supported()) return false;
        try {
            File statusTool = checked(new File(ctx.getApplicationInfo().nativeLibraryDir,
                    "librmgususfs_status.so"), STATUS_HASH);
            return active(status(ctx, statusTool));
        } catch (Exception e) {
            return false;
        }
    }

    static String activate(Context ctx) throws Exception {
        if (!supported()) throw new IllegalStateException("S26 Ultra android16/6.12/4k kernel required");
        File nativeDir = new File(ctx.getApplicationInfo().nativeLibraryDir);
        File loader = checked(new File(nativeDir, "librmgususfs_loader.so"), LOADER_HASH);
        File statusTool = checked(new File(nativeDir, "librmgususfs_status.so"), STATUS_HASH);
        Reply identity = rootCommand(ctx, "id -u; id -Z; uname -r", 15);
        if (identity.exit != 0 || !identity.output.startsWith("0\n"))
            throw new IllegalStateException("Grant DFRoot superuser access first: " + identity.output);
        String rootContext = null;
        for (String line : identity.output.split("\\n"))
            if (line.matches("u:r:[A-Za-z0-9_]+:s0")) rootContext = line;
        if (rootContext == null) throw new IllegalStateException("Root SELinux context unavailable");
        JSONObject before = status(ctx, statusTool);
        if (active(before)) return "SusFS is already active: " + before;
        if (before.getBoolean("available"))
            throw new IllegalStateException("SusFS is partially active; refusing another load: " + before);
        JSONObject queries = before.getJSONObject("queries");
        for (String key : new String[]{"version", "variant", "features"}) {
            JSONObject query = queries.getJSONObject(key);
            if (!query.getBoolean("terminated") || query.getLong("syscall") != -22)
                throw new IllegalStateException("SusFS state is partial or unknown; refusing a second load: " + before);
        }
        byte[] bytes;
        try (InputStream in = ctx.getAssets().open("susfs/susfs_guard_lkm.ko")) {
            bytes = in.readAllBytes();
        }
        if (!sha256(bytes).equals(MODULE_HASH)) throw new IllegalStateException("SusFS module hash mismatch");
        File module = new File(ctx.getFilesDir(), "susfs_guard_lkm.ko");
        try (FileOutputStream out = new FileOutputStream(module)) { out.write(bytes); }
        checked(module, MODULE_HASH);
        String command = loader.getAbsolutePath() + " " + module.getAbsolutePath() +
                " uname_spoof_enabled=0 hide_modules=kernelsu,susfs_guard_lkm,nomount" +
                " priority_auto_root=1 priority_appid=" + (ctx.getApplicationInfo().uid % 100000) +
                " su_ctx=" + rootContext + " or_su_ctx=" + rootContext + " avc_su_ctx=" + rootContext;
        Reply load = rootCommand(ctx, command, 60);
        JSONObject after = status(ctx, statusTool);
        if (load.exit != 0 || !active(after))
            throw new IllegalStateException("SusFS did not activate; loader exit=" + load.exit +
                    " output=" + load.output + " status=" + after);
        return "SusFS loader exit=" + load.exit + "\n" + load.output + "\nStatus: " + after;
    }
}
