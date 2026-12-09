# HiddenApp Demo (Android 10+ PoC)

Minimal educational proof-of-concept demonstrating how an Android app can completely hide its App Drawer icon on **non-rooted Android 10+ (API 29+)** without triggering AOSP's synthetic Settings icon.

## How It Works

In Android 10+, `LauncherAppsService.shouldShowSyntheticActivity()` only injects a synthetic App Info icon when an app:
1. Requests at least one permission, **and**
2. Declares a launcher activity (`ACTION_MAIN` + `CATEGORY_LAUNCHER`) that is **enabled by default** in `AndroidManifest.xml`.

This demo declares `android.permission.INTERNET` (proving it does not rely on the zero-permissions exemption) and places its launcher intent filter on an `<activity-alias>` with `android:enabled="false"`:

- **On install:** No App Drawer icon and no synthetic Settings icon appear.
- **At runtime:** Tap **Show App Icon** / **Hide App Icon** to toggle the alias via `PackageManager.setComponentEnabledSetting()`.

## How to Open When Hidden

- **Settings → Apps → HiddenApp Demo → Additional settings in the app** (`ACTION_APPLICATION_PREFERENCES`)
- **Deep link:** `hiddenappdemo://open`
- **ADB:** `adb shell am start -n com.example.hiddenappdemo/.MainActivity`

*(The app remains visible in Settings → Apps at all times.)*
