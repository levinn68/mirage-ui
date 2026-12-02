<!-- MIRAGE UI · Product landing page -->
<div align="center">
  <img src="assets/mirage-hero.svg" alt="MIRAGE UI — Beyond One Interface" width="100%" />

  <br/>

  <h1>MIRAGE UI</h1>
  <h3>One platform. Endless ways to make Android yours.</h3>
  <p>A native Android personalization experience built around expressive themes, thoughtful layouts, and a design system that can evolve with you.</p>

  <p>
    <a href="https://github.com/levinn68/mirage-ui"><img src="https://img.shields.io/badge/STATUS-EARLY%20DEVELOPMENT-9B8CFF?style=for-the-badge" alt="Early development"/></a>
    <img src="https://img.shields.io/badge/ANDROID-10%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 10 and newer"/>
    <img src="https://img.shields.io/badge/KOTLIN-NATIVE-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"/>
    <img src="https://img.shields.io/badge/JETPACK_COMPOSE-UI-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/>
  </p>

  <p>
    <a href="#-the-experience">Experience</a> ·
    <a href="#-choose-your-world">Styles</a> ·
    <a href="#-what-were-building">Features</a> ·
    <a href="#-under-the-hood">Architecture</a> ·
    <a href="#-run-it-locally">Build</a>
  </p>
</div>

---

## ✦ The experience

**Your phone is personal. Its interface should feel that way, too.**

MIRAGE UI is an exploration of a more flexible Android experience: a home for visual styles, useful surfaces, and customization tools that work together instead of feeling like a pile of unrelated apps.

The idea is simple: choose a visual direction, make it yours, and keep the experience coherent across the parts MIRAGE UI can legitimately customize.

<div align="center">
  <img src="assets/device-showcase.svg" alt="Three conceptual MIRAGE UI Android screens showing Liquid Glass, Pixel-inspired, and Focus visual directions" width="100%"/>
  <sub>Concept visuals · Illustrative direction, not screenshots of a released app.</sub>
</div>

## 🎨 Choose your world

Different moods. Different design languages. One place to explore them.

| Style direction | The feel |
|---|---|
| **Liquid Glass** | Translucent layers, soft reflections, depth and atmosphere |
| **One UI inspired** | Calm hierarchy, generous spacing and comfortable reach |
| **Pixel Material inspired** | Expressive color, playful shapes and clean surfaces |
| **Nothing inspired** | Monochrome contrast, grids and distinctive geometry |
| **HyperOS inspired** | Dynamic cards and vivid visual language |
| **ColorOS inspired** | Fluid gradients and polished surfaces |
| **OriginOS inspired** | Information-rich widgets and modular layouts |
| **OxygenOS inspired** | Minimal, fast and focused |
| **HarmonyOS inspired** | Connected visual language and cohesive surfaces |
| **ROG Gaming** | High-contrast details and performance-inspired aesthetics |
| **Xperia inspired** | Refined, understated interface |
| **MIRAGE Experimental** | Original concepts that go beyond familiar styles |
| **NOIRÉ · Obsidian Glass** | Futuristic obsidian glass, ice-blue reflections and restrained cyan light |

<div align="center">
  <img src="assets/style-universe.svg" alt="MIRAGE UI visual style universe" width="100%"/>
</div>

<sub>Style names describe visual inspiration only. MIRAGE UI is an independent project, not affiliated with Android device manufacturers or the brands referenced.</sub>

## ✨ What we're building

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>◈ Theme engine</h3>
      <p>Centralized colors, typography, shapes, icons and design tokens for consistent visual experiences.</p>
    </td>
    <td width="50%" valign="top">
      <h3>▦ Custom launcher</h3>
      <p>A personal home screen with app organization, shortcuts and flexible layout options.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>✧ Customization studio</h3>
      <p>Explore, preview and tune a style before applying it to supported surfaces.</p>
    </td>
    <td width="50%" valign="top">
      <h3>▧ Wallpapers & widgets</h3>
      <p>Visual collections and glanceable information designed to fit each style.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>⌁ Compatibility center</h3>
      <p>Understand device capabilities, permissions and feature availability before setup.</p>
    </td>
    <td width="50%" valign="top">
      <h3>↻ Content updates</h3>
      <p>Keep theme packs and app releases organized with a clear update path.</p>
    </td>
  </tr>
</table>

<img src="assets/feature-grid.svg" alt="MIRAGE UI planned feature modules" width="100%"/>

> **Development note:** MIRAGE UI is in its foundation stage. The concepts and feature areas above describe the direction of the project; they are not claims that these features are already shipped.

## 🧭 Project status

| Milestone | Status |
|---|---|
| Public repository and project foundation | Complete |
| Initial Android application scaffold | Complete |
| Style catalog and project documentation | Complete |
| NOIRÉ Obsidian Glass theme preset integration | Integrated beta |
| Debug-build CI workflow | Added, build result not yet verified here |
| MIRAGE design system | Planned |
| Main dashboard and navigation | Planned |
| Theme preview and customization studio | Planned |
| Launcher, wallpaper and widget experiences | Planned |
| Multi-device compatibility testing | Planned |

## 🧩 Under the hood

MIRAGE UI starts as a native Android application. The architecture is intentionally kept small at the foundation stage, with room to split major features into dedicated Gradle modules as the product grows.

```text
mirage-ui/
├── .github/workflows/
│   └── android-ci.yml
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/mirageui/app/
│           └── MainActivity.kt
├── docs/
│   ├── ARCHITECTURE.md
│   └── COMPATIBILITY.md
├── gradle/
│   └── libs.versions.toml
├── themes/
│   └── catalog.json
├── update/
│   └── manifest.json
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

### Built with

- **Kotlin** — application language
- **Jetpack Compose** — native declarative UI
- **Gradle Kotlin DSL** — build configuration
- **Android SDK** — platform integration
- **GitHub Actions** — automated build workflow

## 🚀 Run it locally

### Requirements

- Android Studio with a compatible Android SDK
- JDK 17
- Android SDK Platform 36
- Android 10 (API 29) or newer

### Get the source

```bash
git clone https://github.com/levinn68/mirage-ui.git
cd mirage-ui
```

Open the project in Android Studio, let Gradle sync, then run the `app` configuration on an emulator or Android device.

To build a debug APK:

```bash
gradle :app:assembleDebug
```

The expected output location is:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 🛡️ Built for real Android

MIRAGE UI is designed around supported Android APIs and user-granted permissions. Its core experience does not require root access.

Some system surfaces remain controlled by Android or the device manufacturer. A regular third-party app cannot freely replace the secure lock screen, notification shade, system navigation or OEM control center on every device. Where direct replacement is unavailable, MIRAGE UI will provide supported alternatives and explain the limitation clearly.

- Request permissions only when a feature needs them.
- Keep theme content data-driven; do not execute arbitrary downloaded code.
- Never commit signing keys, API credentials or local machine configuration.
- Check device capabilities at runtime and test on real hardware.

Read the [architecture notes](docs/ARCHITECTURE.md) and [compatibility guide](docs/COMPATIBILITY.md).

## 🤝 Contribute

Have an idea, found a bug, or want to help shape the experience?

1. Open an issue with the proposal or reproduction steps.
2. Keep pull requests focused and explain platform-specific behavior.
3. Include screenshots or build/test evidence for UI changes.
4. Use original or properly licensed assets.

## 📄 License

No open-source license has been selected yet. Until a license is added, all rights are reserved. Public visibility does not automatically grant permission to reuse, modify or redistribute the code.

---

<div align="center">
  <h2>MIRAGE UI</h2>
  <p><strong>Beyond One Interface.</strong></p>
  <sub>Built for Android. Designed for possibilities.</sub>
  <br/><br/>
  <a href="https://github.com/levinn68/mirage-ui">Explore the repository ↗</a>
</div>
