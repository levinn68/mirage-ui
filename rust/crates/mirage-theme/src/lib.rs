//! Semantic color token contracts and built-in theme definitions for MIRAGE UI.

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct ThemeTokens {
    pub background: u32,
    pub surface: u32,
    pub surface_elevated: u32,
    pub opaque_fallback_surface: u32,
    pub text_primary: u32,
    pub text_secondary: u32,
    pub border_subtle: u32,
    pub highlight: u32,
    pub accent_primary: u32,
    pub accent_secondary: u32,
}

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct ThemePreset {
    pub id: &'static str,
    pub name: &'static str,
    pub category: &'static str,
    pub tone_tag: &'static str,
    pub description: &'static str,
    pub tokens: ThemeTokens,
}

pub const DEFAULT_STYLE_ID: &str = "obsidian-glass";

pub fn built_in_presets() -> Vec<ThemePreset> {
    vec![
        ThemePreset {
            id: "obsidian-glass",
            name: "Obsidian Glass",
            category: "Obsidian Glass",
            tone_tag: "Style #1",
            description: "Authentic smoked obsidian glass adapted for all Android devices with silver specular bevels and monochrome slate depth.",
            tokens: ThemeTokens {
                background: 0xFF07080A,
                surface: 0xCC181B20,
                surface_elevated: 0xE6242830,
                opaque_fallback_surface: 0xFF111318,
                text_primary: 0xFFFAFAFA,
                text_secondary: 0xFF919191,
                border_subtle: 0x59FFFFFF,
                highlight: 0x66E2E8F0,
                accent_primary: 0xFFE2E8F0,
                accent_secondary: 0xFFBDFA00,
            },
        },
        ThemePreset {
            id: "liquid-glass",
            name: "Liquid Glass",
            category: "iOS Liquid Glass",
            tone_tag: "iOS 26",
            description: "Translucent sapphire glass layers with luminous silver specular highlights and fluid spring depth.",
            tokens: ThemeTokens {
                background: 0xFF080A12,
                surface: 0xCC1E2333,
                surface_elevated: 0xE6282F45,
                opaque_fallback_surface: 0xFF141824,
                text_primary: 0xFFF5F7FF,
                text_secondary: 0xFFB8C0D6,
                border_subtle: 0x4DFFFFFF,
                highlight: 0x66E2E8FF,
                accent_primary: 0xFF9B8CFF,
                accent_secondary: 0xFF66D9F2,
            },
        },
        ThemePreset {
            id: "obsidian-cyan",
            name: "Obsidian Cyan",
            category: "iOS Liquid Glass",
            tone_tag: "Cool Tone",
            description: "Deep oceanic obsidian glass highlighted with crisp crystalline cyan reflections.",
            tokens: ThemeTokens {
                background: 0xFF050D14,
                surface: 0xCC112430,
                surface_elevated: 0xE6173140,
                opaque_fallback_surface: 0xFF0C1A24,
                text_primary: 0xFFF0FAFF,
                text_secondary: 0xFFA8C8D8,
                border_subtle: 0x4D7CE8FF,
                highlight: 0x66B8F2FF,
                accent_primary: 0xFF38BDF8,
                accent_secondary: 0xFF67E8F9,
            },
        },
        ThemePreset {
            id: "violet-pulse",
            name: "Violet Pulse",
            category: "iOS Liquid Glass",
            tone_tag: "Violet",
            description: "Luminous obsidian glass infused with ambient violet and magenta tones.",
            tokens: ThemeTokens {
                background: 0xFF0E0817,
                surface: 0xCC241936,
                surface_elevated: 0xE6302247,
                opaque_fallback_surface: 0xFF191026,
                text_primary: 0xFFFAF5FF,
                text_secondary: 0xFFC9B8E0,
                border_subtle: 0x4DC084FC,
                highlight: 0x66F0ABFC,
                accent_primary: 0xFFC084FC,
                accent_secondary: 0xFFF472B6,
            },
        },
    ]
}
