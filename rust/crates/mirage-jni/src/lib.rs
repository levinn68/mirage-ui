//! JNI bridge exposing MIRAGE Rust Core to the Kotlin Android Layer.

use jni::objects::{JClass, JString};
use jni::sys::{jboolean, jint, jstring, JNI_FALSE, JNI_TRUE};
use jni::JNIEnv;

#[no_mangle]
pub extern "system" fn Java_com_mirageui_app_core_MirageRustBridge_nativeEngineVersion(
    env: JNIEnv,
    _class: JClass,
) -> jstring {
    env.new_string(mirage_core::ENGINE_VERSION)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_com_mirageui_app_core_MirageRustBridge_nativeDefaultStyleId(
    env: JNIEnv,
    _class: JClass,
) -> jstring {
    env.new_string(mirage_core::DEFAULT_STYLE_ID)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_com_mirageui_app_core_MirageRustBridge_nativeResolveStyleId(
    mut env: JNIEnv,
    _class: JClass,
    requested_id: JString,
) -> jstring {
    let input: String = env
        .get_string(&requested_id)
        .map(|s| s.into())
        .unwrap_or_default();
    let resolved = mirage_core::resolve_style_id(&input);
    env.new_string(resolved)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_com_mirageui_app_core_MirageRustBridge_nativeIsValidStyleId(
    mut env: JNIEnv,
    _class: JClass,
    style_id: JString,
) -> jboolean {
    let input: String = env
        .get_string(&style_id)
        .map(|s| s.into())
        .unwrap_or_default();
    if mirage_core::is_valid_style_id(&input) {
        JNI_TRUE
    } else {
        JNI_FALSE
    }
}

#[no_mangle]
pub extern "system" fn Java_com_mirageui_app_core_MirageRustBridge_nativeDeviceProfile(
    mut env: JNIEnv,
    _class: JClass,
    api_level: jint,
    manufacturer: JString,
) -> jstring {
    let mfr: String = env
        .get_string(&manufacturer)
        .map(|s| s.into())
        .unwrap_or_default();
    let cap = mirage_core::evaluate_device(api_level.max(0) as u32, &mfr);
    let summary = format!(
        "{}|blur={}|hz120={}",
        cap.oem_tier, cap.supports_render_effect_blur, cap.supports_120hz_profile
    );
    env.new_string(summary)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_com_mirageui_app_core_MirageRustBridge_nativeOverlayStatus(
    env: JNIEnv,
    _class: JClass,
    user_enabled: jboolean,
    has_permission: jboolean,
) -> jstring {
    let decision = mirage_core::resolve_overlay_lifecycle(
        user_enabled != JNI_FALSE,
        has_permission != JNI_FALSE,
    );
    env.new_string(decision.status_code)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}
