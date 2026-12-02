package com.mirageui.app.core

/**
 * Thread-safe JNI boundary to MIRAGE Rust Core (`libmirage_core.so`).
 * Uses native Rust code on Android devices and gracefully falls back to
 * identical deterministic contracts during host JVM unit tests.
 */
object MirageRustBridge {
    val isNativeLoaded: Boolean = runCatching {
        System.loadLibrary("mirage_core")
        true
    }.getOrDefault(false)

    private external fun nativeEngineVersion(): String
    private external fun nativeDefaultStyleId(): String
    private external fun nativeResolveStyleId(requestedId: String): String
    private external fun nativeIsValidStyleId(styleId: String): Boolean
    private external fun nativeDeviceProfile(apiLevel: Int, manufacturer: String): String
    private external fun nativeOverlayStatus(userEnabled: Boolean, hasPermission: Boolean): String

    fun engineVersion(): String = if (isNativeLoaded) {
        runCatching { nativeEngineVersion() }.getOrDefault("2.0.0-rust")
    } else {
        "2.0.0-jvm-fallback"
    }

    fun defaultStyleId(): String = if (isNativeLoaded) {
        runCatching { nativeDefaultStyleId() }.getOrDefault("obsidian-glass")
    } else {
        "obsidian-glass"
    }

    fun resolveStyleId(requestedId: String): String = if (isNativeLoaded) {
        runCatching { nativeResolveStyleId(requestedId) }.getOrDefault("obsidian-glass")
    } else {
        if (isValidStyleId(requestedId)) requestedId else "obsidian-glass"
    }

    fun isValidStyleId(styleId: String): Boolean = if (isNativeLoaded) {
        runCatching { nativeIsValidStyleId(styleId) }.getOrDefault(false)
    } else {
        styleId.isNotEmpty() &&
            styleId.length <= 64 &&
            !styleId.startsWith('-') &&
            !styleId.endsWith('-') &&
            styleId.all { it in 'a'..'z' || it in '0'..'9' || it == '-' }
    }

    fun deviceProfile(apiLevel: Int, manufacturer: String): String = if (isNativeLoaded) {
        runCatching { nativeDeviceProfile(apiLevel, manufacturer) }
            .getOrDefault("universal-android|blur=${apiLevel >= 31}|hz120=${apiLevel >= 30}")
    } else {
        "universal-android|blur=${apiLevel >= 31}|hz120=${apiLevel >= 30}"
    }

    fun overlayStatus(userEnabled: Boolean, hasPermission: Boolean): String = if (isNativeLoaded) {
        runCatching { nativeOverlayStatus(userEnabled, hasPermission) }.getOrDefault("STOPPED_BY_USER")
    } else {
        when {
            !userEnabled -> "STOPPED_BY_USER"
            !hasPermission -> "AWAITING_PERMISSION"
            else -> "ACTIVE"
        }
    }
}
