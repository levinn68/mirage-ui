# MIRAGE UI

**Universal Android Personalization Platform**

MIRAGE UI is a native Android project exploring a modular way to personalize the Android experience through multiple OS-inspired visual styles. It is not an operating-system replacement and does not claim unrestricted access to protected Android system surfaces.

> **Tagline:** Beyond One Interface.

## Project goals

- A customizable launcher and home-screen experience.
- Multiple independent visual style packs, not limited to Liquid Glass.
- Theme, icon, wallpaper, and widget systems.
- Device-aware capability detection and graceful fallbacks.
- Optional integrations that require explicit Android permissions.
- Separate app updates and downloadable theme-content updates.

## Initial design families

The first catalog is planned to include iOS-inspired Liquid Glass, One UI-inspired, Pixel-inspired Material, Nothing-inspired monochrome, HyperOS-inspired, ColorOS-inspired, OriginOS-inspired, OxygenOS-inspired, HarmonyOS-inspired, ROG gaming, Xperia-inspired, and an original Futuristic style.

These are independent design inspirations. MIRAGE UI will use original assets and implementation rather than bundling proprietary system assets.

## Repository layout

- `app/` — Android application.
- `gradle/` — version catalog and build configuration.
- `themes/catalog.json` — initial style catalog metadata.
- `update/manifest.json` — update metadata contract for future releases.
- `docs/` — architecture and compatibility notes.
- `.github/workflows/` — CI build workflow.

## Build

Open this repository in a recent Android Studio release with JDK 17 installed, allow Gradle sync, then run the `app` configuration on an Android device or emulator.

Command-line debug build:

```bash
gradle :app:assembleDebug
```

The generated APK is located at:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Platform baseline

- Native Android application.
- Minimum SDK: Android 10 (API 29).
- Compile / target SDK: API 36 in the initial scaffold.
- Kotlin + Jetpack Compose.
- Root access is not required for the core app.

Actual feature availability depends on Android version, OEM restrictions, and user-granted permissions. See [Compatibility](docs/COMPATIBILITY.md).

## Project status

**Stage:** Repository scaffold / foundation.

The repository is not yet a complete theme engine or production APK. Features will be implemented incrementally and validated on multiple Android vendors.

## Contributing

Please open an issue before large architectural changes. Keep modules focused, avoid proprietary OEM assets, document permission requirements, and include build/test evidence with pull requests.
