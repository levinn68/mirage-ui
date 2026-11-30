<!-- MIRAGE UI README | Visual project landing page -->
<div align="center">
  <img src="assets/mirage-hero.svg" alt="MIRAGE UI — Beyond One Interface" width="100%" />
  <br/>
  <p><strong>Universal Android Personalization Platform</strong></p>
  <p>One app. Multiple visual worlds. Your Android, your way.</p>
  <p>
    <a href="https://github.com/levinn68/mirage-ui"><img src="https://img.shields.io/badge/Repository-Public-8B9CFF?style=for-the-badge&logo=github&logoColor=white" alt="Public repository"/></a>
    <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android"/>
    <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"/>
    <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/>
  </p>
  <p>
    <a href="#-vision">Vision</a> ·
    <a href="#-style-universe">Style universe</a> ·
    <a href="#-features">Features</a> ·
    <a href="#-architecture">Architecture</a> ·
    <a href="#-getting-started">Getting started</a>
  </p>
</div>

---

## ✦ Vision

**MIRAGE UI is built around one simple idea: Android should not have to look the same every day.**

MIRAGE UI is a native Android personalization project exploring multiple interface styles through one cohesive application. Switch the visual direction, explore different design languages, and shape a home-screen experience that feels like yours.

The goal is not to replace Android itself. It is to create a flexible personalization layer that works with Android's documented APIs, device capabilities, and user-granted permissions.

## 🎨 Style universe

A growing collection of visual directions, each with its own identity.

<img src="assets/style-universe.svg" alt="MIRAGE UI style universe concept board" width="100%"/>

| Style family | Direction |
|---|---|
| Liquid Glass | Translucent layers, depth and soft reflections |
| One UI inspired | Calm hierarchy and comfortable reach |
| Pixel Material inspired | Expressive color and clean surfaces |
| Nothing inspired | Monochrome, contrast and distinctive geometry |
| HyperOS inspired | Dynamic cards and vivid visual language |
| ColorOS inspired | Fluid gradients and polished surfaces |
| OriginOS inspired | Information-rich widgets and layouts |
| OxygenOS inspired | Minimal, fast and focused |
| HarmonyOS inspired | Connected visual language |
| ROG Gaming | High-contrast performance aesthetic |
| Xperia inspired | Refined, understated interface |
| Futuristic | Original MIRAGE visual experiments |

*These are design inspirations, not official products or affiliations. MIRAGE UI will use original assets and implementation.*

## ✨ Features

<img src="assets/feature-grid.svg" alt="MIRAGE UI planned feature modules" width="100%"/>

| Area | Planned capability |
|---|---|
| Theme Engine | Colors, typography, icons and design tokens |
| Launcher | Custom home screen, app grid and shortcuts |
| Customization Studio | Preview and configure visual styles |
| Wallpapers | Browse and apply wallpaper collections |
| Widgets | Customizable widget experiences |
| Compatibility Center | Detect device capabilities and explain limitations |
| Update Engine | Separate app releases from theme-content updates |

> **Project status:** This repository currently contains the Android foundation, project documentation, style catalog metadata and CI workflow. The feature list above is the product roadmap, not a claim that every feature is already implemented.

## 🧩 Architecture

The project starts as a clean single Android application module. Feature boundaries will be extracted into independent Gradle modules as implementation grows.

```text
mirage-ui/
├── .github/
│   └── workflows/
│       └── android-ci.yml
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

### Technology

- **Kotlin** — primary application language
- **Jetpack Compose** — declarative native UI
- **Gradle Kotlin DSL** — build configuration
- **Android SDK** — platform integration
- **GitHub Actions** — automated debug-build workflow

## 📱 Getting started

### Requirements

- Android Studio with a compatible Android SDK
- JDK 17
- Android SDK Platform 36
- Android 10 (API 29) or newer for the initial app baseline

### Build locally

Clone the repository:

```bash
git clone https://github.com/levinn68/mirage-ui.git
cd mirage-ui
```

Open the project in Android Studio, allow Gradle sync, then run the `app` configuration on an emulator or Android device.

Build a debug APK from the command line:

```bash
gradle :app:assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

The GitHub Actions workflow also builds the debug APK for pushes and pull requests targeting `main`.

## 🛡️ Compatibility & privacy

MIRAGE UI is designed to work without root access for its core experience. Android and OEM restrictions still apply.

Some system surfaces cannot be replaced by ordinary third-party apps. For example, the secure lock screen, notification shade, system navigation, and OEM control center remain controlled by Android or the device manufacturer. Where direct replacement is unavailable, MIRAGE UI will provide supported alternatives instead of pretending system restrictions do not exist.

- Permissions are requested only when a related feature needs them.
- Theme packages are data-driven; downloaded themes will not execute arbitrary code.
- Signing keys, credentials and local machine configuration must never be committed.
- Device-specific features require runtime capability checks and real-device testing.

Read the [Architecture](docs/ARCHITECTURE.md) and [Compatibility](docs/COMPATIBILITY.md) notes.

## 🗺️ Roadmap

- [x] Create public GitHub repository
- [x] Establish native Android project foundation
- [x] Add initial visual style catalog
- [x] Add architecture and compatibility documentation
- [x] Add automated debug-build workflow
- [ ] Build MIRAGE Design System
- [ ] Implement main dashboard and navigation
- [ ] Build theme preview and customization studio
- [ ] Implement launcher foundation
- [ ] Add wallpaper and widget experiences
- [ ] Implement theme-content update flow
- [ ] Validate on multiple Android OEM devices

## 🤝 Contributing

Ideas, bug reports and thoughtful contributions are welcome.

1. Open an issue describing the proposal or problem.
2. Keep changes focused and document platform limitations.
3. Include screenshots or build/test evidence for UI changes.
4. Avoid proprietary OEM assets and unlicensed resources.

## 📄 License

A license has not yet been selected. Until one is added to this repository, all rights are reserved by the copyright holder. Please do not assume the project is open for reuse or redistribution merely because the repository is public.

---

<div align="center">
  <strong>MIRAGE UI</strong><br/>
  <sub>Beyond One Interface.</sub><br/><br/>
  <sub>Built for Android. Designed for possibilities.</sub>
</div>
