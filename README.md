# ChargeGlow

ChargeGlow is a minimal Android charging screensaver inspired by the understated charging indicators on OLED phones. It runs as an Android DreamService, so Android manages when it appears and when it stops.

## Display

- Shows only a battery icon and battery percentage.
- Keeps the indicator near the lower centre of the display.
- The icon and percentage move together, gliding slowly within a small bounded area rather than wandering across the screen.
- Uses a pure-black background and a deliberately subdued indicator.
- Requests Android's dim DreamService mode.
- No clock, date, charging label, progress bar, network permission, analytics, ads, wake locks or persistent background service.

## Install and enable

1. Install the APK.
2. Open ChargeGlow and preview the charging display if desired.
3. Tap **Choose ChargeGlow as your screensaver**.
4. In Android's Screen saver settings, select ChargeGlow.
5. Set **When to start** to **While charging**.

On a Pixel 3, look under **Settings > Display > Screen saver**. The exact path can vary by Android version.

## OLED / burn-in notes

The display uses black pixels everywhere except the small battery indicator. The icon and percentage glide together through a bounded lower-centre area over approximately 65–90 seconds per movement. This avoids keeping the indicator locked to one exact pixel position while preserving a stable, Samsung-like placement.

ChargeGlow requests Android's dim DreamService mode and renders the indicator with low opacity. These measures reduce repeated bright exposure of the same OLED pixels, but no software can guarantee that burn-in will never occur. A third-party DreamService cannot reproduce every hardware and system-level protection used by a manufacturer's built-in AOD. OLED wear still depends on panel condition, brightness, temperature and cumulative use. The Pixel 3's panel is also an older OLED panel, so keeping the display as dim as comfortably readable is sensible.

## Build

Requirements: JDK 17, Android SDK platform 35, Android Build Tools 35.0.0, and Gradle 8.11.1.

```sh
./gradlew assembleDebug
```

The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

## Automated signed releases

Pushing a version tag such as `v1.0.2` runs **Release Android APK**. It builds a signed release APK and attaches it to a GitHub Release.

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
git tag v1.0.2
git push origin v1.0.2
```

The release workflow also supports manual runs from the Actions tab using an existing version tag.

## Compatibility

- Minimum Android version: Android 9 (API 28).
- Built against Android 15 (API 35).
- Intended for Pixel 3 and newer Pixel devices with Android's system screensaver feature.

## License

MIT. See [LICENSE](LICENSE).
