package com.example.hiddenappdemo;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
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
    private Button overlayButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.status_text);
        toggleButton = findViewById(R.id.toggle_button);
        permissionsButton = findViewById(R.id.permissions_button);
        overlayButton = findViewById(R.id.overlay_button);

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

        permissionsButton.setOnClickListener(v -> requestAllRuntimePermissions());

        overlayButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        });

        updateUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUi();
    }

    private List<String> getApplicableRuntimePermissions() {
        List<String> perms = new ArrayList<>();
        perms.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        perms.add(Manifest.permission.ACCESS_FINE_LOCATION);
        perms.add(Manifest.permission.CAMERA);
        perms.add(Manifest.permission.RECORD_AUDIO);
        perms.add(Manifest.permission.READ_CONTACTS);
        perms.add(Manifest.permission.READ_CALENDAR);
        perms.add(Manifest.permission.READ_PHONE_STATE);
        perms.add(Manifest.permission.BODY_SENSORS);
        perms.add(Manifest.permission.ACTIVITY_RECOGNITION);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            perms.add(Manifest.permission.BLUETOOTH_CONNECT);
            perms.add(Manifest.permission.BLUETOOTH_SCAN);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS);
            perms.add(Manifest.permission.NEARBY_WIFI_DEVICES);
            perms.add(Manifest.permission.READ_MEDIA_IMAGES);
            perms.add(Manifest.permission.READ_MEDIA_VIDEO);
            perms.add(Manifest.permission.READ_MEDIA_AUDIO);
        } else {
            perms.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
        return perms;
    }

    private void requestAllRuntimePermissions() {
        List<String> toRequest = new ArrayList<>();
        for (String perm : getApplicableRuntimePermissions()) {
            if (checkSelfPermission(perm) != PackageManager.PERMISSION_GRANTED) {
                toRequest.add(perm);
            }
        }
        if (toRequest.isEmpty()) {
            Toast.makeText(this, "All runtime permissions are already granted", Toast.LENGTH_SHORT)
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

    private String shortName(String perm) {
        int idx = perm.lastIndexOf('.');
        return idx >= 0 ? perm.substring(idx + 1) : perm;
    }

    private void updateUi() {
        boolean visible = isLauncherIconVisible();
        boolean syntheticEnabled = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            syntheticEnabled = getPackageManager()
                    .getSyntheticAppDetailsActivityEnabled(getPackageName());
        }

        List<String> runtimePerms = getApplicableRuntimePermissions();
        int grantedCount = 0;
        String nl = System.lineSeparator();
        StringBuilder permLines = new StringBuilder();
        for (String perm : runtimePerms) {
            boolean granted = checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED;
            if (granted) grantedCount++;
            permLines.append("- ")
                    .append(shortName(perm))
                    .append(": ")
                    .append(granted ? "GRANTED" : "DENIED")
                    .append(nl);
        }

        boolean overlayGranted = Settings.canDrawOverlays(this);

        statusText.setText(
                "Android API: " + Build.VERSION.SDK_INT + nl
                        + "Launcher icon visible: " + (visible ? "YES" : "NO (Hidden)") + nl
                        + "Synthetic App Details icon active: " + syntheticEnabled + nl
                        + "Draw over other apps: " + (overlayGranted ? "GRANTED" : "DENIED") + nl
                        + "Runtime permissions granted: " + grantedCount + "/" + runtimePerms.size() + nl + nl
                        + permLines
                        + nl
                        + "How to reopen when hidden:" + nl
                        + "- Settings -> Apps -> HiddenApp Demo -> Additional settings in the app" + nl
                        + "- Deep link: hiddenappdemo://open" + nl
                        + "- ADB: adb shell am start -n com.example.hiddenappdemo/.MainActivity"
        );

        toggleButton.setText(visible ? "Hide App Icon" : "Show App Icon");
    }
}
