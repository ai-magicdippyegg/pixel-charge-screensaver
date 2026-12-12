# ChargeGlow

ChargeGlow is a lightweight Android charging screensaver inspired by the clean, black charging displays found on OLED phones. It is designed to run as an Android DreamService, so Android itself manages when it appears and when it stops.

This is an Android screensaver rather than a true always-on-display implementation: while it is active, Android keeps the display in its dim screensaver state.

## Features

- Large clock, date, battery percentage and charging state.
- Optional charging progress bar.
- 12/24-hour clock option.
- Soft white, amber, ice-blue and mint palettes.
- Extra dim, low, medium and bright text levels.
- Compact, balanced and large layouts.
- Always-on OLED protection: the complete content group periodically shifts position by a configurable amount.
- No network permission, analytics, ads, wake locks or background service.

## Install and enable

1. Install the APK.
2. Open ChargeGlow and adjust the display settings.
3. Tap Choose ChargeGlow as your screensaver.
4. In Android's Screen saver settings, select ChargeGlow.
5. Set When to start to While charging (or another option you prefer).

The exact path can vary slightly by Android version. On a Pixel 3, look under Settings > Display > Screen saver.

Use Preview screensaver to see the layout without changing the system screensaver selection.

## OLED / burn-in notes

ChargeGlow uses a pure-black background, subdued text, Android's dim-screen DreamService mode, and periodic whole-layout movement. The default brightness is Low, and the default movement is 12 dp every 45 seconds.

These measures reduce static high-contrast exposure, but no software can guarantee that OLED burn-in will never occur. OLED wear varies between panels and with brightness, temperature and usage. For an older Pixel 3 panel, keep brightness at Extra dim or Low, use the shorter movement interval, and avoid leaving the display active unnecessarily. The movement setting is not a substitute for sensible brightness and usage.

The app does not force the display to stay awake or keep a permanent overlay running. Android decides when the screensaver is active.

## Build

Requirements: JDK 17, Android SDK platform 35, Android Build Tools 35.0.0, and Gradle 8.11.1.

On Windows, run:

    gradlew.bat assembleDebug

On macOS or Linux, run:

    ./gradlew assembleDebug

The debug APK is created at app/build/outputs/apk/debug/app-debug.apk.

## Compatibility

- Minimum Android version: Android 9 (API 28).
- Built against Android 15 (API 35).
- Intended for Pixel 3 and newer Pixel devices with the system screensaver feature.

## License

MIT. See LICENSE.
