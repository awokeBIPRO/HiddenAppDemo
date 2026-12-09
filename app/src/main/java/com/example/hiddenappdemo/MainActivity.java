package com.example.hiddenappdemo;

import android.app.Activity;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String LAUNCHER_ALIAS_CLASS = "com.example.hiddenappdemo.LauncherAlias";

    private TextView statusText;
    private Button toggleButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.status_text);
        toggleButton = findViewById(R.id.toggle_button);

        toggleButton.setOnClickListener(v -> {
            boolean currentlyVisible = isLauncherIconVisible();
            setLauncherIconVisible(!currentlyVisible);
            updateUi();
            Toast.makeText(
                    this,
                    currentlyVisible
                            ? "Launcher icon hidden (check your App Drawer)"
                            : "Launcher icon shown (check your App Drawer)",
                    Toast.LENGTH_SHORT
            ).show();
        });

        updateUi();
    }

    private ComponentName getLauncherAliasComponent() {
        return new ComponentName(this, LAUNCHER_ALIAS_CLASS);
    }

    private boolean isLauncherIconVisible() {
        int state = getPackageManager().getComponentEnabledSetting(getLauncherAliasComponent());
        return state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
    }

    private void setLauncherIconVisible(boolean visible) {
        int newState = visible
                ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;

        getPackageManager().setComponentEnabledSetting(
                getLauncherAliasComponent(),
                newState,
                PackageManager.DONT_KILL_APP
        );
    }

    private void updateUi() {
        boolean visible = isLauncherIconVisible();
        boolean syntheticEnabled = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            syntheticEnabled = getPackageManager()
                    .getSyntheticAppDetailsActivityEnabled(getPackageName());
        }

        String nl = System.lineSeparator();
        statusText.setText(
                "Android API: " + Build.VERSION.SDK_INT + nl
                        + "Launcher icon visible: " + (visible ? "YES" : "NO (Hidden)") + nl
                        + "Synthetic App Details icon active: " + syntheticEnabled + nl + nl
                        + "How to reopen when hidden:" + nl
                        + "- Settings -> Apps -> HiddenApp Demo -> Additional settings in the app" + nl
                        + "- Deep link: hiddenappdemo://open" + nl
                        + "- ADB: adb shell am start -n com.example.hiddenappdemo/.MainActivity"
        );

        toggleButton.setText(visible ? "Hide App Icon" : "Show App Icon");
    }
}
