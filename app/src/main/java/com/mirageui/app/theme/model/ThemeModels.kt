package com.mirageui.app.theme.model

object ThemeSchemaVersion {
    const val MIN_SUPPORTED: Int = 1
    const val CURRENT: Int = 1
    const val MAX_SUPPORTED: Int = 1
    const val RECORD_VERSION: Int = 1
}

/**
 * Semantic color token contract (ARGB Long values) shared across the domain and UI layers.
 * Keeps the theme domain strictly decoupled from Compose UI types.
 */
data class ThemeTokens(
    val background: Long = SafeDefaults.background,
    val surface: Long = SafeDefaults.surface,
    val surfaceElevated: Long = SafeDefaults.surfaceElevated,
    val opaqueFallbackSurface: Long = SafeDefaults.opaqueFallbackSurface,
    val textPrimary: Long = SafeDefaults.textPrimary,
    val textSecondary: Long = SafeDefaults.textSecondary,
    val borderSubtle: Long = SafeDefaults.borderSubtle,
    val highlight: Long = SafeDefaults.highlight,
    val accentPrimary: Long = SafeDefaults.accentPrimary,
    val accentSecondary: Long = SafeDefaults.accentSecondary,
    val success: Long = SafeDefaults.success,
    val warning: Long = SafeDefaults.warning,
    val error: Long = SafeDefaults.error,
    val focus: Long = SafeDefaults.focus,
    val scrim: Long = SafeDefaults.scrim
) {
    object SafeDefaults {
        const val background: Long = 0xFF080A12L
        const val surface: Long = 0xCC1E2333L
        const val surfaceElevated: Long = 0xE6282F45L
        const val opaqueFallbackSurface: Long = 0xFF141824L
        const val textPrimary: Long = 0xFFF5F7FFL
        const val textSecondary: Long = 0xFFB8C0D6L
        const val borderSubtle: Long = 0x4DFFFFFFL
        const val highlight: Long = 0x66E2E8FFL
        const val accentPrimary: Long = 0xFF9B8CFFL
        const val accentSecondary: Long = 0xFF66D9F2L
        const val success: Long = 0xFF34D399L
        const val warning: Long = 0xFFFBBF24L
        const val error: Long = 0xFFF87171L
        const val focus: Long = 0xFFA5B4FCL
        const val scrim: Long = 0xB304060CL
    }
}

data class ThemeDefinition(
    val id: String,
    val name: String,
    val description: String,
    val toneTag: String,
    val category: String = "Liquid Glass",
    val schemaVersion: Int = ThemeSchemaVersion.CURRENT,
    val isBuiltIn: Boolean = true,
    val previewAsset: String? = null,
    val tokens: ThemeTokens
)

data class PersistedThemeRecord(
    val activeThemeId: String,
    val themeSchemaVersion: Int,
    val updatedAtEpochMs: Long,
    val recordVersion: Int = ThemeSchemaVersion.RECORD_VERSION
)
