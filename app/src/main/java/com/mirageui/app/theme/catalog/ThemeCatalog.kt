package com.mirageui.app.theme.catalog

import com.mirageui.app.theme.diagnostics.ThemeDiagnosticCode
import com.mirageui.app.theme.diagnostics.ThemeDiagnosticsLogger
import com.mirageui.app.theme.model.ThemeDefinition
import com.mirageui.app.theme.model.ThemeSchemaVersion
import com.mirageui.app.theme.model.ThemeTokens
import com.mirageui.app.theme.validation.ThemeValidationResult
import com.mirageui.app.theme.validation.ThemeValidator

object BuiltInPresets {
    const val DEFAULT_THEME_ID = "liquid-glass"

    val LiquidGlass = ThemeDefinition(
        id = "liquid-glass",
        name = "Liquid Glass",
        description = "Obsidian glass with silver reflections and subtle violet-cyan accents.",
        toneTag = "Default",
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


    val NoireObsidianGlass = ThemeDefinition(
        id = "noire-obsidian-glass",
        name = "NOIRÉ · Obsidian Glass",
        description = "Futuristic obsidian glass with layered midnight surfaces, ice-blue reflections, and restrained cyan light.",
        toneTag = "Futuristic glass",
        schemaVersion = ThemeSchemaVersion.CURRENT,
        isBuiltIn = true,
        previewAsset = "noire_obsidian_glass",
        tokens = ThemeTokens(
            background = 0xFF05080DL,
            surface = 0xC7111B29L,
            surfaceElevated = 0xB81B2B40L,
            opaqueFallbackSurface = 0xFF0B121CL,
            textPrimary = 0xFFF1F7FCL,
            textSecondary = 0xFF91A6B9L,
            borderSubtle = 0x3BB9E7FFL,
            highlight = 0x55B9E7FFL,
            accentPrimary = 0xFFB9E7FFL,
            accentSecondary = 0xFF68D8F4L,
            success = 0xFF58D6A5L,
            warning = 0xFFFFC66DL,
            error = 0xFFFF7885L,
            focus = 0xFF9BE8FFL,
            scrim = 0xD905080DL
        )
    )

    val all: List<ThemeDefinition> = listOf(LiquidGlass, ObsidianCyan, VioletPulse, NoireObsidianGlass)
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
            validList.add(BuiltInPresets.LiquidGlass)
            diagnostics.record(
                ThemeDiagnosticCode.CATALOG_FALLBACK_DEFAULT,
                themeId = BuiltInPresets.DEFAULT_THEME_ID,
                detail = "No valid themes in catalog; using compiled-in default."
            )
        }

        validatedThemes = validList.toList()
        themesById = validatedThemes.associateBy { it.id }
        defaultTheme = themesById[BuiltInPresets.DEFAULT_THEME_ID] ?: validatedThemes.first()

        diagnostics.record(
            ThemeDiagnosticCode.CATALOG_LOADED,
            themeId = defaultTheme.id,
            detail = "Loaded ${validatedThemes.size} valid built-in themes."
        )
    }

    override fun getThemes(): List<ThemeDefinition> = validatedThemes

    override fun findById(id: String): ThemeDefinition? = themesById[id]
}
