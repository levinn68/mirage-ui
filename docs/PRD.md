# MIRAGE UI — Product Requirements Document (PRD)

**Version:** 1.0.0  
**Product:** Universal Android Personalization Platform  
**Platform:** Android 10+ (API 29+)  
**Root Requirement:** None  
**Architecture:** Rust Core + Kotlin Android Layer  
**Distribution:** Universal Android APK  

## 1. Product Vision
MIRAGE UI adalah platform personalisasi Android universal yang memungkinkan pengguna mengubah tampilan dan pengalaman penggunaan smartphone melalui satu aplikasi. MIRAGE berisi kumpulan tema siap pakai gratis yang dikategorikan (iOS Liquid Glass, Obsidian Glass, Pixel Material, One UI, HyperOS, ColorOS, Nothing, Minimal, ROG Gaming, MIRAGE Future) tanpa perlu memasang launcher baru.

**Core Philosophy:** *One Platform. Multiple Styles. Universal Android.*

## 2. Architecture
- **Rust Core**: `mirage-core`, `mirage-style`, `mirage-theme`, `mirage-device`, `mirage-overlay`, `mirage-storage`, `mirage-validation`, `mirage-plugin` via JNI / UniFFI.
- **Kotlin Android Layer**: Jetpack Compose UI, Universal Launcher Engine, Dynamic Island Engine (independent ON/OFF, default OFF), Customization Engine, System Experience, Device Compatibility Engine, Update Center.

## 3. Main Navigation
1. **Home** — Dashboard status perangkat, style aktif, dan aktivasi Universal Home Launcher.
2. **Styles** — Katalog tema siap pakai per kategori, live preview, dan 1-tap apply.
3. **Customize** — Pengaturan ikon, ukuran, wallpaper, dan layout.
4. **Dynamic Island** — Kontrol independen Dynamic Island (ON/OFF, Media, Timer, Call, Notification, Compact Mode).
5. **Settings** — Kompatibilitas perangkat, reset tema, diagnostik, dan info build.
