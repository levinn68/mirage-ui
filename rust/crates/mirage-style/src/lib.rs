//! Style catalog and resolution engine for MIRAGE UI.

use mirage_theme::{built_in_presets, ThemePreset, DEFAULT_STYLE_ID};

pub struct StyleRegistry {
    presets: Vec<ThemePreset>,
}

impl Default for StyleRegistry {
    fn default() -> Self {
        Self::new()
    }
}

impl StyleRegistry {
    pub fn new() -> Self {
        Self {
            presets: built_in_presets(),
        }
    }

    pub fn default_style_id(&self) -> &'static str {
        DEFAULT_STYLE_ID
    }

    pub fn resolve_or_default(&self, requested_id: &str) -> &ThemePreset {
        self.presets
            .iter()
            .find(|p| p.id == requested_id)
            .or_else(|| self.presets.iter().find(|p| p.id == DEFAULT_STYLE_ID))
            .expect("built-in catalog always contains default style")
    }

    pub fn all(&self) -> &[ThemePreset] {
        &self.presets
    }
}
