# ChargeGlow

ChargeGlow is a lightweight Android charging screensaver inspired by the clean, black charging displays found on OLED phones. It runs as an Android DreamService, so Android manages when it appears and when it stops.

## Features

- Large clock, date, battery percentage and charging state.
- Optional charging progress bar and 12/24-hour clock.
- Four subdued colour palettes and four text brightness levels.
- Compact, balanced and large layouts.
- Configurable periodic movement of the entire content group to reduce static OLED wear.
- No network permission, analytics, ads, wake locks or persistent background service.

## Install and enable

1. Install the APK.
2. Open ChargeGlow and adjust the display settings.
3. Tap **Choose ChargeGlow as your screensaver**.
4. In Android's Screen saver settings, select ChargeGlow.
5. Set **When to start** to **While charging**.

On a Pixel 3, look under **Settings > Display > Screen saver**. The exact path can vary by Android version.

## OLED / burn-in notes

ChargeGlow uses a pure-black background, subdued text, Android's dim-screen DreamService mode, and periodic whole-layout movement. The default brightness is Low, and the default movement is 12 dp every 45 seconds.

These measures reduce static high-contrast exposure, but no software can guarantee that OLED burn-in will never occur. OLED wear depends on panel condition, brightness, temperature and cumulative use. For an older Pixel 3 panel, prefer **Extra dim** or **Low**, use the shorter movement interval, and avoid leaving the display active unnecessarily. Movement is not a substitute for sensible brightness and usage.

## Build

Requirements: JDK 17, Android SDK platform 35, Android Build Tools 35.0.0, and Gradle 8.11.1.

```sh
./gradlew assembleDebug
```

The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

## Automated signed releases

Pushing a version tag such as `v1.0.1` runs **Release Android APK**. It builds a signed release APK and attaches it to a GitHub Release.

A persistent signing key is required so future updates can install over previous versions. Create a keystore once and keep it safe:

```sh
keytool -genkeypair -v -keystore chargeglow-release.jks -alias chargeglow -keyalg RSA -keysize 2048 -validity 10000
```

Add these four repository Actions secrets under **Settings > Secrets and variables > Actions**:

- `RELEASE_KEYSTORE_BASE64`: Base64 encoding of the entire `chargeglow-release.jks` file (PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("chargeglow-release.jks"))`).
- `RELEASE_KEYSTORE_PASSWORD`: the keystore password.
- `RELEASE_KEY_ALIAS`: `chargeglow` (or the alias you chose).
- `RELEASE_KEY_PASSWORD`: the key password.

Keep a secure backup of the keystore and passwords. **Never commit the keystore or put it in a public release.** If the signing key is lost, you will not be able to publish normally signed updates that install over this app.

Then create and push a tag:

```sh
git tag v1.0.1
git push origin v1.0.1
```

The release workflow also supports manual runs from the Actions tab using an existing version tag.

## Compatibility

- Minimum Android version: Android 9 (API 28).
- Built against Android 15 (API 35).
- Intended for Pixel 3 and newer Pixel devices with Android's system screensaver feature.

## License

MIT. See [LICENSE](LICENSE).
