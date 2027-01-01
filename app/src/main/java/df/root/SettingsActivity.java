package df.root;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.materialswitch.MaterialSwitch;

public class SettingsActivity extends AppCompatActivity {
    private android.widget.TextView bootGuardMessage;
    private com.google.android.material.button.MaterialButton confirmBootButton;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_settings);
        MaterialToolbar toolbar = findViewById(R.id.settingsBar);
        toolbar.setNavigationOnClickListener(v -> finish());

        SharedPreferences prefs = createDeviceProtectedStorageContext()
                .getSharedPreferences(ExploitRunner.PREFS_NAME, Context.MODE_PRIVATE);
        ComponentName receiver = new ComponentName(this, BootReceiver.class);
        bootGuardMessage = findViewById(R.id.bootGuardMessage);
        confirmBootButton = findViewById(R.id.confirmBootButton);
        confirmBootButton.setOnClickListener(v -> {
            if (BootGuard.confirmHealthy(this)) updateBootGuardMessage();
        });
        MaterialSwitch boot = findViewById(R.id.bootSwitch);
        boot.setChecked(getPackageManager().getComponentEnabledSetting(receiver) ==
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED);
        boot.setOnCheckedChangeListener((button, enabled) -> {
            BootGuard.manualChange(this, enabled);
            updateBootGuardMessage();
        });
        rowToggle(R.id.bootRow, boot);
        updateBootGuardMessage();

        bind(prefs, "soft_reboot", false, R.id.softRebootRow, R.id.softRebootSwitch);
        bind(prefs, "disable_modules", false,
                R.id.disableModulesRow, R.id.disableModulesSwitch);
        if (ExternalSusfs.selected(this)) {
            findViewById(R.id.susfsRow).setVisibility(View.GONE);
        } else if (SusfsSupport.supported()) {
            bind(prefs, "susfs_enabled", true, R.id.susfsRow, R.id.susfsSwitch);
        } else {
            findViewById(R.id.susfsRow).setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bootGuardMessage != null) updateBootGuardMessage();
    }

    private void updateBootGuardMessage() {
        bootGuardMessage.setVisibility(BootGuard.stopped(this) ? View.VISIBLE : View.GONE);
        confirmBootButton.setVisibility(BootGuard.needsConfirmation(this) ? View.VISIBLE : View.GONE);
    }

    private void bind(SharedPreferences prefs, String key, boolean defaultValue,
                      int rowId, int switchId) {
        MaterialSwitch control = findViewById(switchId);
        control.setChecked(prefs.getBoolean(key, defaultValue));
        control.setOnCheckedChangeListener((button, enabled) ->
                prefs.edit().putBoolean(key, enabled).apply());
        rowToggle(rowId, control);
    }

    private void rowToggle(int rowId, MaterialSwitch control) {
        View row = findViewById(rowId);
        row.setOnClickListener(v -> control.setChecked(!control.isChecked()));
    }
}
