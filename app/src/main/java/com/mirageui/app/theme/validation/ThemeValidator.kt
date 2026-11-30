package com.mirageui.app.theme.validation

import com.mirageui.app.theme.diagnostics.ThemeDiagnosticCode
import com.mirageui.app.theme.model.PersistedThemeRecord
import com.mirageui.app.theme.model.ThemeDefinition
import com.mirageui.app.theme.model.ThemeSchemaVersion

sealed interface ThemeValidationResult {
    data object Valid : ThemeValidationResult
    data class Invalid(val code: ThemeDiagnosticCode, val reason: String) : ThemeValidationResult
}

class ThemeValidator {

    fun isValidThemeId(id: String): Boolean {
        return id.length in 1..64 && ID_REGEX.matches(id)
    }

    fun isSupportedSchemaVersion(version: Int): Boolean {
        return version in ThemeSchemaVersion.MIN_SUPPORTED..ThemeSchemaVersion.MAX_SUPPORTED
    }

    fun validateDefinition(definition: ThemeDefinition): ThemeValidationResult {
        if (!isValidThemeId(definition.id)) {
            return ThemeValidationResult.Invalid(
                ThemeDiagnosticCode.APPLY_VALIDATION_FAILED,
                "Theme ID must be lowercase kebab-case."
            )
        }
        if (definition.name.isBlank() || definition.name.length > 40) {
            return ThemeValidationResult.Invalid(
                ThemeDiagnosticCode.APPLY_VALIDATION_FAILED,
                "Theme name must be between 1 and 40 characters."
            )
        }
        if (definition.description.isBlank() || definition.description.length > 180) {
            return ThemeValidationResult.Invalid(
                ThemeDiagnosticCode.APPLY_VALIDATION_FAILED,
                "Theme description must be between 1 and 180 characters."
            )
        }
        if (!isSupportedSchemaVersion(definition.schemaVersion)) {
            return ThemeValidationResult.Invalid(
                ThemeDiagnosticCode.RESTORE_FALLBACK_UNSUPPORTED_SCHEMA,
                "Unsupported theme schema version: ${definition.schemaVersion}."
            )
        }
        val asset = definition.previewAsset
        if (asset != null && (!ASSET_KEY_REGEX.matches(asset) || asset.contains(".."))) {
            return ThemeValidationResult.Invalid(
                ThemeDiagnosticCode.APPLY_VALIDATION_FAILED,
                "Preview asset must be a safe bundled asset key."
            )
        }
        val tokens = definition.tokens
        if (!hasOpaqueAlpha(tokens.background) ||
            !hasOpaqueAlpha(tokens.opaqueFallbackSurface) ||
            !hasOpaqueAlpha(tokens.textPrimary)
        ) {
            return ThemeValidationResult.Invalid(
                ThemeDiagnosticCode.APPLY_VALIDATION_FAILED,
                "Primary backdrop, fallback surface, and primary text must be opaque."
            )
        }
        return ThemeValidationResult.Valid
    }

    fun validatePersistedRecord(
        record: PersistedThemeRecord,
        knownThemeIds: Set<String>
    ): ThemeValidationResult {
        if (!isSupportedSchemaVersion(record.themeSchemaVersion)) {
            return ThemeValidationResult.Invalid(
                ThemeDiagnosticCode.RESTORE_FALLBACK_UNSUPPORTED_SCHEMA,
                "Stored schema version ${record.themeSchemaVersion} is not supported."
            )
        }
        if (!isValidThemeId(record.activeThemeId)) {
            return ThemeValidationResult.Invalid(
                ThemeDiagnosticCode.RESTORE_FALLBACK_CORRUPT,
                "Stored theme ID format is invalid."
            )
        }
        if (record.activeThemeId !in knownThemeIds) {
            return ThemeValidationResult.Invalid(
                ThemeDiagnosticCode.RESTORE_FALLBACK_UNKNOWN_ID,
                "Stored theme ID is not present in the catalog."
            )
        }
        return ThemeValidationResult.Valid
    }

    private fun hasOpaqueAlpha(argb: Long): Boolean {
        val alpha = (argb ushr 24) and 0xFFL
        return alpha == 0xFFL
    }

    private companion object {
        val ID_REGEX = Regex("^[a-z0-9]+(-[a-z0-9]+)*$")
        val ASSET_KEY_REGEX = Regex("^[a-z0-9_\\-]{1,64}$")
    }
}
