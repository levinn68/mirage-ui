# MIRAGE UI: Modular Style & Overlay Architecture

## Product rule

MIRAGE is a personalization platform. A launcher presentation is one selectable style, not the application identity. Liquid Glass is one catalog entry and must never become a hard-coded dependency of the launcher core.

## Runtime layers

1. MIRAGE Core — app lifecycle, navigation, capability checks, preferences and diagnostics.
2. Launcher Runtime — home surface, app drawer, dock, gestures, widgets and app launching.
3. Style Runtime — resolves a style ID to tokens, components, layout rules, icon treatment and motion profile.
4. Overlay Runtime — independently enabled surfaces such as Dynamic Island and floating panels.
5. Android Adapter Layer — documented Android APIs, permission flows, notification/media integration and OEM compatibility.

A style may customize launcher presentation, but it cannot own or start overlay services. Overlays may read shared design tokens but remain independent of the selected style.

## Style contract

- Every style has a stable, unique ID.
- Persist the selected ID, not a serialized Compose tree.
- Resolve unknown or removed IDs to the default style safely.
- Keep style assets declarative and versioned.
- Do not download or execute Kotlin/DEX code as a theme.
- Keep layout, typography, color, icon mapping, wallpaper and motion settings independently overridable.
- Respect Android font scale, display size, dark mode and reduced-motion preferences.
- A style marked PREVIEW or IN_DEVELOPMENT must not be presented as production-ready.

The first catalog is LauncherStyleCatalog. It intentionally lists style identities and availability separately from the existing Theme Engine, which manages theme content and persistence.

## Dynamic Island contract

Dynamic Island is an optional overlay capability, not part of a launcher style.

- User preference enabled and Android overlay permission are separate states.
- When disabled, the overlay runtime must stop and remove its window.
- When enabled without permission, show a clear permission explanation and an explicit action to Android overlay settings.
- Never silently enable overlay permission or use Accessibility Service to bypass Android security.
- Media, timer, call and notification sources are independent feature gates.
- Notification content is opt-in and defaults off.
- Do not capture notification content beyond what is required for the active feature.
- Handle process death, permission revocation, screen-off and service teardown.
- Overlay windows must not block taps outside the island, must expose accessible labels, and must have a reduced-motion fallback.

The current DynamicIslandPreferencesStore only persists user intent and exposes the permission check. The overlay service, notification listener, media-session adapter and settings UI are follow-up implementation steps; they are not claimed to be complete by this foundation commit.

## Suggested package boundaries

    com.mirageui.app/
      core/
      launcher/
      style/
      theme/
      overlay/
        dynamicisland/
        notifications/
      platform/
        permissions/
        media/

## Delivery sequence

### Phase A — Foundation
- Catalog-driven style identities and availability.
- Independent Dynamic Island preferences.
- Architecture boundaries and permission contract.
- Build and unit-test baseline.

### Phase B — Runtime wiring
- Style selection state persisted independently from theme assets.
- Style renderer/token provider consumed by launcher surfaces.
- Dynamic Island settings screen with ON/OFF and source toggles.
- Overlay permission explanation and settings deep link.

### Phase C — Android integrations
- Foreground overlay service with safe lifecycle.
- MediaSession integration for media controls.
- Timer and call state adapters using supported Android APIs.
- Optional NotificationListenerService with explicit user enablement.
- Overlay interaction, accessibility and reduced-motion testing.

### Phase D — Multi-style expansion
- Implement styles one by one against the same style contract.
- Snapshot tests for each style and screen size.
- Performance and memory budgets for animations and wallpapers.

## Compatibility boundary

The app remains an ordinary Android application and optional default launcher. It cannot replace privileged SystemUI, alter the lock screen securely, or guarantee identical notification/call integration across all OEMs. Features that depend on special access must show their permission state and gracefully degrade when unavailable.
