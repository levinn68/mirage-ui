# MIRAGE UI Architecture

## Product boundary

MIRAGE UI is an Android personalization application. It is not a replacement Android operating system, custom ROM, or privileged system framework. Each feature must use documented Android APIs and explain any special permission it requires.

## Planned modules

| Module | Responsibility |
| --- | --- |
| app | Application entry point, navigation, dependency wiring |
| core:common | Shared models, result types, utilities |
| core:designsystem | Tokens, typography, reusable Compose components |
| core:device | Android version, OEM, display, and capability detection |
| feature:home | Home dashboard and customization entry points |
| feature:themes | Theme catalog, preview, install, and apply flows |
| feature:launcher | Optional default-launcher experience |
| feature:widgets | Widget configuration and host-facing features |
| feature:wallpaper | Wallpaper browsing and application |
| feature:settings | App preferences and permission status |
| feature:updates | App release metadata and theme catalog updates |

The initial repository starts as a single `:app` module. Modules will be extracted when their boundaries and dependencies are implemented, rather than creating empty modules prematurely.

## Theme model

A theme is data-driven and versioned. It may define:
- color tokens and typography references;
- icon references and supported icon mappings;
- wallpaper references;
- widget presets;
- launcher layout preferences;
- animation preferences with performance fallbacks.

Theme packages must not contain executable code. The app validates metadata, asset sizes, schema version, and checksums before applying downloaded content.

Built-in and imported theme packs live under `themes/packs/<pack-id>/`. Each pack provides a `pack.json` descriptor and semantic `tokens.json`; optional `icons/`, `wallpapers/`, and `previews/` directories hold data-only assets. The NOIRÉ · Obsidian Glass pack is registered as an integrated beta preset. Its binary source assets remain in the prepared source archive until imported and checksum-verified in the repository.

## Update model

App binary updates and theme-content updates are separate:
- App updates use a trusted distribution channel and Android's package installation/update flow. User confirmation may be required for sideloaded APKs.
- Theme updates download signed or integrity-checked data packages and do not require reinstalling the APK.

The update manifest is only a metadata contract at this stage. Signature verification, release publishing, and download handling are not implemented yet.

## Security and privacy

- Never commit signing keys, credentials, or local.properties.
- Use HTTPS for remote metadata and assets.
- Verify content integrity before import.
- Request sensitive Android permissions only when a user enables the related feature.
- Do not use Accessibility Service as a general-purpose shortcut around Android security boundaries.
