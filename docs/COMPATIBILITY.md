# Android Compatibility

## Initial baseline

- Minimum supported version: Android 10 (API 29).
- Compile SDK: API 36.
- Target SDK: API 36.
- Root: not required for the core experience.

These values are the initial project baseline and will be reviewed against current Play distribution requirements before release.

## Compatibility strategy

MIRAGE UI detects device capabilities at runtime and enables only supported features. OEM-specific behavior must be isolated behind capability checks and tested on physical devices.

## Feature boundaries

| Experience | Expected implementation |
| --- | --- |
| Home screen | A launcher can be provided and selected by the user as the default Home app. |
| Icons and wallpapers | Supported through launcher/theme and wallpaper APIs, subject to OEM behavior. |
| Widgets | Android AppWidget APIs and custom widget configuration. |
| Lock screen | Custom lock-screen-like experience is limited; replacing the secure system lock screen is not generally available to ordinary apps. |
| Notification shade | The system notification shade cannot be fully replaced by an ordinary app. A companion notification experience may be offered with explicit notification access where appropriate. |
| Control center / quick settings | The OEM system panel cannot be universally replaced. Quick Settings tiles and in-app alternatives are possible within Android API limits. |
| Volume panel | A full system-wide replacement is not generally available; in-app controls and supported overlays are limited alternatives. |
| Recent apps / system Settings | Controlled by Android and the device manufacturer; MIRAGE UI cannot replace these globally without privileged system integration. |
| Gestures | Launcher-level gestures are possible; system-wide gestures remain OS/OEM controlled. |

## Test matrix

The planned test matrix includes:
- Android 10, 12, 13, 14, 15, and newer supported releases.
- Pixel / AOSP-like devices.
- Samsung One UI.
- Xiaomi / Redmi / POCO HyperOS or MIUI variants.
- OPPO / realme ColorOS variants.
- vivo OriginOS / Funtouch OS variants.
- ASUS ROG / Zenfone.

No device family should be marked fully compatible until tested on real hardware.
