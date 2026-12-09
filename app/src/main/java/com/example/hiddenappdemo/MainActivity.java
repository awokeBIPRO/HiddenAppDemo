package com.example.hiddenappdemo;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private static final String LAUNCHER_ALIAS_CLASS = "com.example.hiddenappdemo.LauncherAlias";
    private static final int REQ_PERMISSIONS = 1001;

    private TextView statusText;
    private Button toggleButton;
    private Button permissionsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.status_text);
        toggleButton = findViewById(R.id.toggle_button);
        permissionsButton = findViewById(R.id.permissions_button);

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

        permissionsButton.setOnClickListener(v -> requestTestPermissions());

        updateUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUi();
    }

    private void requestTestPermissions() {
        List<String> toRequest = new ArrayList<>();
        if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            toRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            toRequest.add(Manifest.permission.POST_NOTIFICATIONS);
        }

        if (toRequest.isEmpty()) {
            Toast.makeText(this, "All test permissions are already granted", Toast.LENGTH_SHORT)
                    .show();
            return;
        }
        requestPermissions(toRequest.toArray(new String[0]), REQ_PERMISSIONS);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERMISSIONS) {
            updateUi();
        }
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

    private String permStatus(String permission) {
        return checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
                ? "GRANTED"
                : "DENIED";
    }

    private void updateUi() {
        boolean visible = isLauncherIconVisible();
        boolean syntheticEnabled = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            syntheticEnabled = getPackageManager()
                    .getSyntheticAppDetailsActivityEnabled(getPackageName());
        }

        String notifStatus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? permStatus(Manifest.permission.POST_NOTIFICATIONS)
                : "GRANTED (pre-API 33)";

        String nl = System.lineSeparator();
        statusText.setText(
                "Android API: " + Build.VERSION.SDK_INT + nl
                        + "Launcher icon visible: " + (visible ? "YES" : "NO (Hidden)") + nl
                        + "Synthetic App Details icon active: " + syntheticEnabled + nl + nl
                        + "Permissions:" + nl
                        + "- INTERNET: " + permStatus(Manifest.permission.INTERNET) + nl
                        + "- COARSE_LOCATION: " + permStatus(Manifest.permission.ACCESS_COARSE_LOCATION) + nl
                        + "- POST_NOTIFICATIONS: " + notifStatus + nl + nl
                        + "How to reopen when hidden:" + nl
                        + "- Settings -> Apps -> HiddenApp Demo -> Additional settings in the app" + nl
                        + "- Deep link: hiddenappdemo://open" + nl
                        + "- ADB: adb shell am start -n com.example.hiddenappdemo/.MainActivity"
        );

        toggleButton.setText(visible ? "Hide App Icon" : "Show App Icon");
    }
}
