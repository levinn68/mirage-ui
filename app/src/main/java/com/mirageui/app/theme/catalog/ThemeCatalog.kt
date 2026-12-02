package com.mirageui.app.theme.catalog

import com.mirageui.app.core.MirageRustBridge
import com.mirageui.app.theme.diagnostics.ThemeDiagnosticCode
import com.mirageui.app.theme.diagnostics.ThemeDiagnosticsLogger
import com.mirageui.app.theme.model.ThemeDefinition
import com.mirageui.app.theme.model.ThemeSchemaVersion
import com.mirageui.app.theme.model.ThemeTokens
import com.mirageui.app.theme.validation.ThemeValidationResult
import com.mirageui.app.theme.validation.ThemeValidator

object BuiltInPresets {
    val DEFAULT_THEME_ID: String = MirageRustBridge.defaultStyleId()

    val ObsidianGlass = ThemeDefinition(
        id = "obsidian-glass",
        name = "Obsidian Glass",
        description = "Style #1 · Smoked obsidian glass with silver specular bevels, OX+G4 icon pack, and monochrome stone depth.",
        toneTag = "Style #1",
        category = "Obsidian Glass",
        schemaVersion = ThemeSchemaVersion.CURRENT,
        isBuiltIn = true,
        previewAsset = "preset_obsidian_glass",
        tokens = ThemeTokens(
            background = 0xFF07080AL,
            surface = 0xCC181B20L,
            surfaceElevated = 0xE6242830L,
            opaqueFallbackSurface = 0xFF111318L,
            textPrimary = 0xFFFAFAFAL,
            textSecondary = 0xFF919191L,
            borderSubtle = 0x59FFFFFFL,
            highlight = 0x66E2E8F0L,
            accentPrimary = 0xFFE2E8F0L,
            accentSecondary = 0xFFBDFA00L,
            success = 0xFF34D399L,
            warning = 0xFFFBBF24L,
            error = 0xFFF87171L,
            focus = 0xFFCBD5E1L,
            scrim = 0xB3030406L
        )
    )

    val LiquidGlass = ThemeDefinition(
        id = "liquid-glass",
        name = "Liquid Glass",
        description = "Translucent sapphire glass with silver reflections and subtle violet-cyan accents.",
        toneTag = "iOS 26",
        category = "iOS Liquid Glass",
        schemaVersion = ThemeSchemaVersion.CURRENT,
        isBuiltIn = true,
        previewAsset = "preset_liquid_glass",
        tokens = ThemeTokens(
            background = 0xFF080A12L,
            surface = 0xCC1E2333L,
            surfaceElevated = 0xE6282F45L,
            opaqueFallbackSurface = 0xFF141824L,
            textPrimary = 0xFFF5F7FFL,
            textSecondary = 0xFFB8C0D6L,
            borderSubtle = 0x4DFFFFFFL,
            highlight = 0x66E2E8FFL,
            accentPrimary = 0xFF9B8CFFL,
            accentSecondary = 0xFF66D9F2L,
            success = 0xFF34D399L,
            warning = 0xFFFBBF24L,
            error = 0xFFF87171L,
            focus = 0xFFA5B4FCL,
            scrim = 0xB304060CL
        )
    )

    val ObsidianCyan = ThemeDefinition(
        id = "obsidian-cyan",
        name = "Obsidian Cyan",
        description = "Deep oceanic obsidian glass highlighted with crisp crystalline cyan.",
        toneTag = "Cool tone",
        category = "iOS Liquid Glass",
        schemaVersion = ThemeSchemaVersion.CURRENT,
        isBuiltIn = true,
        previewAsset = "preset_obsidian_cyan",
        tokens = ThemeTokens(
            background = 0xFF050D14L,
            surface = 0xCC112430L,
            surfaceElevated = 0xE6173140L,
            opaqueFallbackSurface = 0xFF0C1A24L,
            textPrimary = 0xFFF0FAFFL,
            textSecondary = 0xFFA8C8D8L,
            borderSubtle = 0x4D7CE8FFL,
            highlight = 0x66B8F2FFL,
            accentPrimary = 0xFF38BDF8L,
            accentSecondary = 0xFF67E8F9L,
            success = 0xFF34D399L,
            warning = 0xFFFBBF24L,
            error = 0xFFF87171L,
            focus = 0xFF7DD3FCL,
            scrim = 0xB303080DL
        )
    )

    val VioletPulse = ThemeDefinition(
        id = "violet-pulse",
        name = "Violet Pulse",
        description = "Luminous obsidian glass infused with ambient violet and magenta tones.",
        toneTag = "Violet",
        category = "iOS Liquid Glass",
        schemaVersion = ThemeSchemaVersion.CURRENT,
        isBuiltIn = true,
        previewAsset = "preset_violet_pulse",
        tokens = ThemeTokens(
            background = 0xFF0E0817L,
            surface = 0xCC241936L,
            surfaceElevated = 0xE6302247L,
            opaqueFallbackSurface = 0xFF191026L,
            textPrimary = 0xFFFAF5FFL,
            textSecondary = 0xFFC9B8E0L,
            borderSubtle = 0x4DC084FCL,
            highlight = 0x66F0ABFCL,
            accentPrimary = 0xFFC084FCL,
            accentSecondary = 0xFFF472B6L,
            success = 0xFF34D399L,
            warning = 0xFFFBBF24L,
            error = 0xFFF87171L,
            focus = 0xFFD8B4FEL,
            scrim = 0xB308040EL
        )
    )

    val all: List<ThemeDefinition> = listOf(ObsidianGlass, LiquidGlass, ObsidianCyan, VioletPulse)
}

interface ThemeCatalog {
    val defaultTheme: ThemeDefinition
    fun getThemes(): List<ThemeDefinition>
    fun findById(id: String): ThemeDefinition?
}

class BuiltInThemeCatalog(
    private val diagnostics: ThemeDiagnosticsLogger,
    private val validator: ThemeValidator = ThemeValidator(),
    rawDefinitions: List<ThemeDefinition> = BuiltInPresets.all
) : ThemeCatalog {

    private val validatedThemes: List<ThemeDefinition>
    private val themesById: Map<String, ThemeDefinition>

    override val defaultTheme: ThemeDefinition

    init {
        val seenIds = LinkedHashSet<String>()
        val validList = mutableListOf<ThemeDefinition>()

        for (candidate in rawDefinitions) {
            when (val result = validator.validateDefinition(candidate)) {
                is ThemeValidationResult.Valid -> {
                    if (seenIds.add(candidate.id)) {
                        validList.add(candidate)
                    } else {
                        diagnostics.record(
                            ThemeDiagnosticCode.CATALOG_ITEM_SKIPPED,
                            themeId = candidate.id,
                            detail = "Duplicate theme ID skipped."
                        )
                    }
                }
                is ThemeValidationResult.Invalid -> {
                    diagnostics.record(
                        ThemeDiagnosticCode.CATALOG_ITEM_SKIPPED,
                        themeId = candidate.id,
                        detail = result.reason
                    )
                }
            }
        }

        if (validList.isEmpty()) {
            validList.add(BuiltInPresets.ObsidianGlass)
            diagnostics.record(
                ThemeDiagnosticCode.CATALOG_FALLBACK_DEFAULT,
                themeId = BuiltInPresets.DEFAULT_THEME_ID,
                detail = "No valid themes in catalog; using compiled-in Obsidian Glass default."
            )
        }

        validatedThemes = validList.toList()
        themesById = validatedThemes.associateBy { it.id }
        defaultTheme = themesById[BuiltInPresets.DEFAULT_THEME_ID] ?: validatedThemes.first()

        diagnostics.record(
            ThemeDiagnosticCode.CATALOG_LOADED,
            themeId = defaultTheme.id,
            detail = "Loaded ${validatedThemes.size} valid built-in themes (Rust Core ${MirageRustBridge.engineVersion()})."
        )
    }

    override fun getThemes(): List<ThemeDefinition> = validatedThemes

    override fun findById(id: String): ThemeDefinition? = themesById[id]
}
