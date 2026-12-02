//! Central MIRAGE UI Rust Core orchestrator.

pub use mirage_device::{evaluate_device, DeviceCapabilities};
pub use mirage_overlay::{resolve_overlay_lifecycle, OverlayDecision};
pub use mirage_style::StyleRegistry;
pub use mirage_theme::DEFAULT_STYLE_ID;
pub use mirage_validation::is_valid_style_id;

pub const ENGINE_VERSION: &str = "2.0.0-rust";

pub fn resolve_style_id(requested: &str) -> &'static str {
    let registry = StyleRegistry::new();
    if !is_valid_style_id(requested) {
        return registry.default_style_id();
    }
    registry.resolve_or_default(requested).id
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn obsidian_glass_is_default_style_one() {
        assert_eq!(DEFAULT_STYLE_ID, "obsidian-glass");
        assert_eq!(resolve_style_id("unknown-id"), "obsidian-glass");
        assert_eq!(resolve_style_id("liquid-glass"), "liquid-glass");
    }

    #[test]
    fn overlay_lifecycle_enforces_user_opt_in() {
        assert!(!resolve_overlay_lifecycle(false, true).should_attach_window);
        assert!(!resolve_overlay_lifecycle(true, false).should_attach_window);
        assert!(resolve_overlay_lifecycle(true, true).should_attach_window);
    }

    #[test]
    fn device_capability_detects_oem_and_blur() {
        let cap = evaluate_device(34, "ASUS");
        assert_eq!(cap.oem_tier, "asus-zenui");
        assert!(cap.supports_render_effect_blur);
        assert!(cap.supports_120hz_profile);
    }
}
