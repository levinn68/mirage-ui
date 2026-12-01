package com.mirageui.app.style

/** A visual system is a selectable style, not the launcher itself. */
data class LauncherStyle(
    val id: String,
    val displayName: String,
    val description: String,
    val family: StyleFamily,
    val status: StyleAvailability,
    val supportsDarkMode: Boolean = true,
    val supportsDynamicColor: Boolean = false
)

enum class StyleFamily { APPLE_INSPIRED, GOOGLE_INSPIRED, SAMSUNG_INSPIRED, MINIMAL, GAMING, ORIGINAL }
enum class StyleAvailability { PREVIEW, IN_DEVELOPMENT, AVAILABLE }

object LauncherStyleCatalog {
    const val DEFAULT_STYLE_ID = "mirage-liquid-glass"

    val all = listOf(
        LauncherStyle("mirage-liquid-glass", "Liquid Glass", "Translucent surfaces, depth, soft highlights and fluid motion.", StyleFamily.APPLE_INSPIRED, StyleAvailability.IN_DEVELOPMENT),
        LauncherStyle("pixel-material", "Pixel Material", "Expressive color, clear hierarchy and adaptive surfaces.", StyleFamily.GOOGLE_INSPIRED, StyleAvailability.PREVIEW, supportsDynamicColor = true),
        LauncherStyle("one-ui", "One UI", "Comfortable reach zones, large headings and calm surfaces.", StyleFamily.SAMSUNG_INSPIRED, StyleAvailability.PREVIEW),
        LauncherStyle("minimal", "Minimal", "Low-noise layout, restrained color and reduced motion.", StyleFamily.MINIMAL, StyleAvailability.PREVIEW),
        LauncherStyle("rog-gaming", "ROG Gaming", "High-contrast information and gaming-oriented visual density.", StyleFamily.GAMING, StyleAvailability.PREVIEW),
        LauncherStyle("mirage-future", "MIRAGE Future", "An original futuristic interface language.", StyleFamily.ORIGINAL, StyleAvailability.PREVIEW)
    )

    private val byId = all.associateBy(LauncherStyle::id)

    init {
        require(byId.size == all.size) { "Launcher style IDs must be unique." }
        require(DEFAULT_STYLE_ID in byId) { "Default launcher style must exist." }
    }

    fun find(id: String): LauncherStyle? = byId[id]
    fun requireStyle(id: String): LauncherStyle = find(id) ?: error("Unknown launcher style: $id")
}
