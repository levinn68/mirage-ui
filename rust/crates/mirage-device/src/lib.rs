//! Device capability model for universal Android compatibility (API 29+).

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct DeviceCapabilities {
    pub api_level: u32,
    pub supports_render_effect_blur: bool,
    pub supports_120hz_profile: bool,
    pub oem_tier: &'static str,
}

pub fn evaluate_device(api_level: u32, manufacturer: &str) -> DeviceCapabilities {
    let m = manufacturer.to_ascii_lowercase();
    let oem_tier = if m.contains("xiaomi") || m.contains("redmi") || m.contains("poco") {
        "xiaomi-hyperos"
    } else if m.contains("samsung") {
        "samsung-oneui"
    } else if m.contains("google") {
        "google-pixel"
    } else if m.contains("asus") {
        "asus-zenui"
    } else if m.contains("oppo") || m.contains("oneplus") || m.contains("realme") {
        "oplus-coloros"
    } else if m.contains("vivo") || m.contains("iqoo") {
        "vivo-originos"
    } else {
        "universal-android"
    };

    DeviceCapabilities {
        api_level,
        supports_render_effect_blur: api_level >= 31,
        supports_120hz_profile: api_level >= 30,
        oem_tier,
    }
}
