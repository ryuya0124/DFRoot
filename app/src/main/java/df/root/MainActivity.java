package df.root;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements IReporter {
    private static final String TAG = "dfroot";

    private MaterialButton btnRun;
    private MaterialButton btnSusfs;
    private MaterialButton btnDisableModules;
    private NestedScrollView outputScroll;
    private TextView outputView;
    private TextView statusValue;
    private TextView statusDescription;
    private TextView backendDetail;
    private MaterialAutoCompleteTextView backendDropdown;
    private Context deContext;
    private SharedPreferences preferences;
    private String selectedPackage;
    private boolean running;
    private boolean mediaCacheRunning;
    private boolean logStarted;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Executor worker = Executors.newSingleThreadExecutor();

    private static final class BackendEntry {
        final String packageName;
        final String label;
        BackendEntry(String packageName, String label) {
            this.packageName = packageName;
            this.label = label;
        }
    }

    @Override
    public void report(String message) {
        Log.i(TAG, message.trim());
        main.post(() -> {
            if (message.contains("bootstrap: caching stock /data/media labels")) {
                mediaCacheRunning = true;
                updateStatus();
            } else if (message.contains("bootstrap: /data/media sehash cached") ||
                    message.contains("bootstrap: WARNING - media cache skipped or failed")) {
                mediaCacheRunning = false;
                updateStatus();
            }
            if (!logStarted) {
                outputView.setText("");
                logStarted = true;
            }
            outputView.append(message);
            outputScroll.post(() -> outputScroll.smoothScrollTo(0, outputView.getBottom()));
        });
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        deContext = createDeviceProtectedStorageContext();
        preferences = deContext.getSharedPreferences(ExploitRunner.PREFS_NAME, Context.MODE_PRIVATE);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.topBar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() != R.id.action_settings) return false;
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        });

        btnRun = findViewById(R.id.btnRun);
        btnSusfs = findViewById(R.id.btnSusfs);
        btnDisableModules = findViewById(R.id.btnDisableModules);
        outputScroll = findViewById(R.id.outputScroll);
        outputView = findViewById(R.id.outputView);
        statusValue = findViewById(R.id.statusValue);
        statusDescription = findViewById(R.id.statusDescription);
        backendDetail = findViewById(R.id.backendDetail);
        backendDropdown = findViewById(R.id.backendDropdown);

        configureBackends();
        btnRun.setOnClickListener(v -> {
            running = true;
            logStarted = false;
            outputView.setText("");
            updateStatus();
            worker.execute(this::runExploit);
        });
        btnSusfs.setVisibility(SusfsSupport.supported() || ExternalSusfs.selected(this)
                ? View.VISIBLE : View.GONE);
        btnSusfs.setOnClickListener(v -> {
            if (ExternalSusfs.selected(this)) {
                ExternalSusfs.open(this);
                return;
            }
            btnSusfs.setEnabled(false);
            worker.execute(() -> {
                try { report(SusfsSupport.activate(this) + "\n"); }
                catch (Exception e) { report(getString(R.string.result_susfs_error, e.getMessage()) + "\n"); }
                finally {
                    boolean active = SusfsSupport.isActive(this);
                    main.post(() -> setSusfsState(active));
                }
            });
        });
        btnDisableModules.setOnClickListener(v -> {
            btnDisableModules.setEnabled(false);
            worker.execute(() -> {
                report(ModuleRecovery.disable(this));
                main.post(() -> btnDisableModules.setEnabled(true));
            });
        });
        updateStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (btnRun != null) {
            configureBackends();
            updateStatus();
            refreshSusfs();
        }
    }

    private void refreshSusfs() {
        boolean available = SusfsSupport.supported() || ExternalSusfs.selected(this);
        btnSusfs.setVisibility(available ? View.VISIBLE : View.GONE);
        if (!available) return;
        boolean external = ExternalSusfs.selected(this);
        TextView subtitle = findViewById(R.id.susfsSubtitle);
        subtitle.setText(external ? R.string.susfs_external_subtitle : R.string.susfs_subtitle);
        if (external) {
            btnSusfs.setText(R.string.susfs_external_action);
            btnSusfs.setEnabled(true);
        } else {
            btnSusfs.setEnabled(false);
            worker.execute(() -> {
                boolean active = SusfsSupport.isActive(this);
                main.post(() -> setSusfsState(active));
            });
        }
    }

    private void setSusfsState(boolean active) {
        btnSusfs.setText(active ? R.string.susfs_active_action : R.string.susfs_action);
        btnSusfs.setEnabled(!active);
    }

    private void configureBackends() {
        PackageManager pm = getPackageManager();
        List<BackendEntry> entries = new ArrayList<>();
        boolean pinned = BackendCatalog.pinnedRoute();
        BackendCatalog.ManagerStatus next =
                BackendCatalog.inspect(pm, "com.rifsxd.ksunext");
        BackendCatalog.ManagerStatus official =
                BackendCatalog.inspect(pm, "me.weishu.kernelsu");
        if (!pinned || next.installed)
            entries.add(new BackendEntry("com.rifsxd.ksunext",
                    pinned && next.compatible
                            ? getString(R.string.backend_version, "KernelSU-Next",
                                    BackendCatalog.requiredUapi(next.backendPackage))
                            : "KernelSU-Next"));
        if (!pinned || official.installed)
            entries.add(new BackendEntry("me.weishu.kernelsu",
                    pinned && official.compatible
                            ? getString(R.string.backend_version, "KernelSU",
                                    BackendCatalog.requiredUapi(official.backendPackage))
                            : "KernelSU"));
        for (ApplicationInfo app : pm.getInstalledApplications(0)) {
            if ((app.flags & ApplicationInfo.FLAG_SYSTEM) != 0) continue;
            if (app.packageName.equals("com.rifsxd.ksunext") ||
                    app.packageName.equals("me.weishu.kernelsu")) continue;
            if (BackendCatalog.pinnedRoute()) {
                BackendCatalog.ManagerStatus status =
                        BackendCatalog.inspect(pm, app.packageName);
                if (!status.compatible && !status.spoofed) continue;
                String label = status.spoofed ? getString(R.string.backend_spoofed_label)
                        : pm.getApplicationLabel(app).toString();
                if (status.compatible)
                    label = getString(R.string.backend_version, label,
                            BackendCatalog.requiredUapi(status.backendPackage));
                entries.add(new BackendEntry(app.packageName, label));
                continue;
            } else if (!BackendCatalog.hasManagerDaemon(app)) continue;
            entries.add(new BackendEntry(app.packageName, pm.getApplicationLabel(app).toString()));
        }
        entries.sort((a, b) -> a.label.compareToIgnoreCase(b.label));

        List<String> labels = new ArrayList<>();
        for (BackendEntry entry : entries) labels.add(entry.label);
        backendDropdown.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, labels));
        backendDropdown.setOnItemClickListener((parent, view, index, id) -> {
            BackendEntry entry = entries.get(index);
            selectBackend(entry);
            preferences.edit().putString(ExploitRunner.PREF_SU_MANAGER, entry.packageName).apply();
            refreshSusfs();
        });

        String saved = preferences.getString(ExploitRunner.PREF_SU_MANAGER,
                "com.rifsxd.ksunext");
        BackendEntry current = null;
        for (BackendEntry entry : entries) {
            if (entry.packageName.equals(saved)) { current = entry; break; }
        }
        if (current == null || !BackendCatalog.inspect(pm, current.packageName).compatible) {
            current = null;
            for (BackendEntry entry : entries) {
                if (BackendCatalog.inspect(pm, entry.packageName).compatible) {
                    current = entry;
                    break;
                }
            }
            if (current == null && !entries.isEmpty()) current = entries.get(0);
        }
        if (current != null && !current.packageName.equals(saved)) {
            preferences.edit().putString(ExploitRunner.PREF_SU_MANAGER, current.packageName).apply();
        }
        if (current != null) selectBackend(current);
        else {
            selectedPackage = null;
            backendDropdown.setText("", false);
            backendDetail.setText(R.string.backend_none);
        }
    }

    private void selectBackend(BackendEntry entry) {
        selectedPackage = entry.packageName;
        backendDropdown.setText(entry.label, false);
        BackendCatalog.ManagerStatus status = BackendCatalog.inspect(
                getPackageManager(), entry.packageName);
        boolean pinned = BackendCatalog.pinnedRoute();
        String requirements = pinned ? BackendCatalog.supportedVersions(
                status.backendPackage == null ? entry.packageName : status.backendPackage)
                : getString(R.string.backend_generic_requirements);
        String details = pinned ? entry.label + "\n"
                : getString(R.string.backend_generic_version, entry.label) + "\n";
        if (!status.installed)
            details += getString(R.string.backend_missing, requirements);
        else if (!status.compatible)
            details += getString(R.string.backend_incompatible, status.versionName,
                    status.versionCode, requirements);
        else
            details += getString(R.string.backend_installed, status.versionName,
                    status.versionCode) + "\n" + getString(pinned ? R.string.backend_help
                    : R.string.backend_generic_help);
        backendDetail.setText(details);
        if (pinned && !BackendCatalog.phoneVerifiedBuild())
            backendDetail.append("\n" + getString(R.string.backend_experimental_help));
        if (btnRun != null) updateStatus();
    }

    private void updateStatus() {
        boolean active = new File("/dev/df").exists();
        boolean supported = ExploitRunner.deviceKmi() != null &&
                android.os.Build.SUPPORTED_ABIS.length > 0 &&
                "arm64-v8a".equals(android.os.Build.SUPPORTED_ABIS[0]);
        statusValue.setText(running ? R.string.status_running :
                active ? R.string.status_active : R.string.status_ready);
        statusDescription.setText(mediaCacheRunning ? R.string.media_cache_processing :
                active ? R.string.status_description_active :
                supported ? R.string.status_description_ready : R.string.status_unsupported);
        btnRun.setText(active ? R.string.root_active_button : R.string.launch_root);
        btnRun.setEnabled(supported && !running && !active && selectedPackage != null &&
                BackendCatalog.inspect(getPackageManager(), selectedPackage).compatible);
    }

    private void runExploit() {
        try {
            int rc = ExploitRunner.run(deContext, this);
            if (rc == 0 && SusfsSupport.supported() &&
                    !ExternalSusfs.selected(this) &&
                    preferences.getBoolean("susfs_enabled", true)) {
                try { report(SusfsSupport.activate(this) + "\n"); }
                catch (Exception e) { report(getString(R.string.result_susfs_error, e.getMessage()) + "\n"); }
            }
            int result = rc == 0 ? R.string.result_success : R.string.result_failed;
            main.post(() -> Toast.makeText(this, result, Toast.LENGTH_LONG).show());
        } catch (Exception e) {
            Log.e(TAG, "exploit exception", e);
            report(getString(R.string.result_exception, e.getMessage()) + "\n");
        } finally {
            main.post(() -> {
                running = false;
                updateStatus();
                refreshSusfs();
            });
        }
    }
}
