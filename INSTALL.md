# Install

## Requirements

- JDK 17
- Android SDK with `compileSdk = 37` (`compileSdkMinor = 2`), `buildToolsVersion = "37.0.0"`
- Device running Android API 37+ (`arm64-v8a`)
- Gradle 9.8.2 (provided via `./gradlew`, AGP 9.4.1)

Set `ANDROID_HOME` or create an untracked `local.properties` with `sdk.dir=/path/to/android-sdk`.

## Build

```sh
./gradlew :app:assembleRelease
```

### Optional Release Signing

Release builds automatically sign if `~/.android/personal-release.properties` exists:

```properties
storeFile=/path/to/personal-release.jks
storePassword=<store-password>
keyAlias=<key-alias>
keyPassword=<key-password>
```

Keep the keystore and properties file out of git. Without them, release APKs build unsigned.

## Install & Grant Permission

Install the built APK (`app/build/outputs/apk/release/app-release.apk` or `app-release-unsigned.apk` once signed), then grant `WRITE_SECURE_SETTINGS` via `adb`:

```sh
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell pm grant com.simple.extradimtile android.permission.WRITE_SECURE_SETTINGS
```

## Usage

- Add the **Extra Dim** tile from Quick Settings edit mode.
- Tap the tile to toggle `reduce_bright_colors_activated`.
- Long-press the tile to open the slider (`reduce_bright_colors_level`, range `25`–`90`; left is dimmer, right is brighter).

## Notes

- `android:allowBackup="false"` is set. Last toggled state and slider level are kept in device-only SharedPreferences (`extra_dim_state`).
- Keep your release keystore backed up privately to update an installed APK in place without uninstalling.
