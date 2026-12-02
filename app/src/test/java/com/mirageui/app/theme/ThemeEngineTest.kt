package com.mirageui.app.theme

import com.mirageui.app.launcher.IosAppIconKind
import com.mirageui.app.launcher.IosIconPackMapper
import com.mirageui.app.theme.catalog.BuiltInPresets
import com.mirageui.app.theme.catalog.BuiltInThemeCatalog
import com.mirageui.app.theme.data.ThemeRepository
import com.mirageui.app.theme.diagnostics.InMemoryThemeDiagnosticsLogger
import com.mirageui.app.theme.diagnostics.ThemeDiagnosticCode
import com.mirageui.app.theme.domain.ApplyOutcome
import com.mirageui.app.theme.domain.RestoreOutcome
import com.mirageui.app.theme.domain.ThemeManager
import com.mirageui.app.theme.model.PersistedThemeRecord
import com.mirageui.app.theme.model.ThemeDefinition
import com.mirageui.app.theme.model.ThemeSchemaVersion
import com.mirageui.app.theme.model.ThemeTokens
import com.mirageui.app.theme.ui.ThemeStateHolder
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

private class FakeThemeRepository(
    var stored: PersistedThemeRecord? = null,
    var failReads: Boolean = false,
    var failWrites: Boolean = false,
    var writeGate: CompletableDeferred<Unit>? = null
) : ThemeRepository {
    var writeCount: Int = 0

    override suspend fun readPersistedRecord(): Result<PersistedThemeRecord?> {
        if (failReads) return Result.failure(IOException("Corrupt preference store"))
        return Result.success(stored)
    }

    override suspend fun savePersistedRecord(record: PersistedThemeRecord): Result<Unit> {
        writeGate?.await()
        writeCount++
        if (failWrites) return Result.failure(IOException("Disk write failed"))
        stored = record
        return Result.success(Unit)
    }
}

class ThemeEngineTest {

    @Test
    fun t001_freshInstallLoadsLiquidGlassDefault() = runTest {
        val diagnostics = InMemoryThemeDiagnosticsLogger()
        val catalog = BuiltInThemeCatalog(diagnostics)
        val repo = FakeThemeRepository(stored = null)
        val manager = ThemeManager(catalog, repo, diagnostics)

        val outcome = manager.restoreActiveTheme()

        assertTrue(outcome is RestoreOutcome.Fallback)
        assertEquals(BuiltInPresets.DEFAULT_THEME_ID, manager.getActiveTheme().id)
        assertEquals(ThemeDiagnosticCode.RESTORE_FALLBACK_MISSING, (outcome as RestoreOutcome.Fallback).code)
    }

    @Test
    fun t002_catalogLoadsFourUniqueBuiltInPresetsAndSkipsInvalidEntries() {
        val diagnostics = InMemoryThemeDiagnosticsLogger()
        val malformed = ThemeDefinition(
            id = "BAD ID WITH SPACES",
            name = "Broken",
            description = "Should be excluded",
            toneTag = "Bad",
            tokens = ThemeTokens()
        )
        val duplicate = BuiltInPresets.ObsidianCyan.copy(name = "Duplicate Cyan")
        val catalog = BuiltInThemeCatalog(
            diagnostics = diagnostics,
            rawDefinitions = BuiltInPresets.all + listOf(malformed, duplicate)
        )

        val themes = catalog.getThemes()
        assertEquals(listOf("liquid-glass", "obsidian-cyan", "violet-pulse", "noire-obsidian-glass"), themes.map { it.id })
        assertTrue(diagnostics.events().any { it.code == ThemeDiagnosticCode.CATALOG_ITEM_SKIPPED })
    }

    @Test
    fun noireObsidianGlassPresetIsValidAndCanBeAppliedAndRestored() = runTest {
        val diagnostics = InMemoryThemeDiagnosticsLogger()
        val catalog = BuiltInThemeCatalog(diagnostics)
        val repo = FakeThemeRepository()
        val manager = ThemeManager(catalog, repo, diagnostics)

        val preset = catalog.findById("noire-obsidian-glass")
        assertEquals("NOIRÉ · Obsidian Glass", preset?.name)
        assertEquals(0xFF05080DL, preset?.tokens?.background)
        assertEquals(0xFFB9E7FFL, preset?.tokens?.accentPrimary)

        val applied = manager.applyTheme("noire-obsidian-glass")
        assertTrue(applied is ApplyOutcome.Success)
        assertEquals("noire-obsidian-glass", repo.stored?.activeThemeId)

        val relaunched = ThemeManager(catalog, repo, InMemoryThemeDiagnosticsLogger())
        val restored = relaunched.restoreActiveTheme()
        assertTrue(restored is RestoreOutcome.Restored)
        assertEquals("noire-obsidian-glass", relaunched.getActiveTheme().id)
    }

    @Test
    fun t003_and_t012_selectingThemeUpdatesPreviewOnlyWithoutMutatingActiveOrStorage() = runTest {
        val diagnostics = InMemoryThemeDiagnosticsLogger()
        val catalog = BuiltInThemeCatalog(diagnostics)
        val repo = FakeThemeRepository()
        val manager = ThemeManager(catalog, repo, diagnostics)
        val holder = ThemeStateHolder(manager, diagnostics, backgroundScope)

        holder.selectTheme("obsidian-cyan")

        assertEquals("obsidian-cyan", holder.uiState.value.selectedThemeId)
        assertEquals("liquid-glass", holder.uiState.value.activeTheme.id)
        assertEquals(0, repo.writeCount)
        assertNull(repo.stored)
    }

    @Test
    fun t004_t005_t006_applyPersistsAndRestoresAcrossProcessRestart() = runTest {
        val diagnostics = InMemoryThemeDiagnosticsLogger()
        val catalog = BuiltInThemeCatalog(diagnostics)
        val repo = FakeThemeRepository()
        val manager = ThemeManager(catalog, repo, diagnostics)

        val applyCyan = manager.applyTheme("obsidian-cyan")
        assertTrue(applyCyan is ApplyOutcome.Success)
        assertEquals("obsidian-cyan", manager.getActiveTheme().id)
        assertEquals("obsidian-cyan", repo.stored?.activeThemeId)
        assertEquals(ThemeSchemaVersion.CURRENT, repo.stored?.themeSchemaVersion)

        val relaunchedManager = ThemeManager(catalog, repo, InMemoryThemeDiagnosticsLogger())
        val restore = relaunchedManager.restoreActiveTheme()
        assertTrue(restore is RestoreOutcome.Restored)
        assertEquals("obsidian-cyan", relaunchedManager.getActiveTheme().id)

        val applyViolet = relaunchedManager.applyTheme("violet-pulse")
        assertTrue(applyViolet is ApplyOutcome.Success)
        assertEquals("violet-pulse", relaunchedManager.getActiveTheme().id)
    }

    @Test
    fun t007_resetToDefaultRestoresAndPersistsLiquidGlass() = runTest {
        val diagnostics = InMemoryThemeDiagnosticsLogger()
        val catalog = BuiltInThemeCatalog(diagnostics)
        val repo = FakeThemeRepository()
        val manager = ThemeManager(catalog, repo, diagnostics)

        manager.applyTheme("violet-pulse")
        assertEquals("violet-pulse", manager.getActiveTheme().id)

        val reset = manager.resetToDefault()
        assertTrue(reset is ApplyOutcome.Success)
        assertEquals("liquid-glass", manager.getActiveTheme().id)
        assertEquals("liquid-glass", repo.stored?.activeThemeId)
    }

    @Test
    fun t008_unknownPersistedIdFallsBackSafelyAndRepairsStorage() = runTest {
        val diagnostics = InMemoryThemeDiagnosticsLogger()
        val catalog = BuiltInThemeCatalog(diagnostics)
        val repo = FakeThemeRepository(
            stored = PersistedThemeRecord(
                activeThemeId = "deleted-theme-id",
                themeSchemaVersion = ThemeSchemaVersion.CURRENT,
                updatedAtEpochMs = 1L
            )
        )
        val manager = ThemeManager(catalog, repo, diagnostics)

        val outcome = manager.restoreActiveTheme()

        assertTrue(outcome is RestoreOutcome.Fallback)
        assertEquals(ThemeDiagnosticCode.RESTORE_FALLBACK_UNKNOWN_ID, (outcome as RestoreOutcome.Fallback).code)
        assertEquals("liquid-glass", manager.getActiveTheme().id)
        assertEquals("liquid-glass", repo.stored?.activeThemeId)
    }

    @Test
    fun t009_unsupportedSchemaVersionFallsBackWithoutCrash() = runTest {
        val diagnostics = InMemoryThemeDiagnosticsLogger()
        val catalog = BuiltInThemeCatalog(diagnostics)
        val repo = FakeThemeRepository(
            stored = PersistedThemeRecord(
                activeThemeId = "obsidian-cyan",
                themeSchemaVersion = 99,
                updatedAtEpochMs = 1L
            )
        )
        val manager = ThemeManager(catalog, repo, diagnostics)

        val outcome = manager.restoreActiveTheme()

        assertTrue(outcome is RestoreOutcome.Fallback)
        assertEquals(ThemeDiagnosticCode.RESTORE_FALLBACK_UNSUPPORTED_SCHEMA, (outcome as RestoreOutcome.Fallback).code)
        assertEquals("liquid-glass", manager.getActiveTheme().id)
    }

    @Test
    fun t010_storageWriteFailurePreservesPreviousActiveTheme() = runTest {
        val diagnostics = InMemoryThemeDiagnosticsLogger()
        val catalog = BuiltInThemeCatalog(diagnostics)
        val repo = FakeThemeRepository()
        val manager = ThemeManager(catalog, repo, diagnostics)

        manager.applyTheme("obsidian-cyan")
        assertEquals("obsidian-cyan", manager.getActiveTheme().id)

        repo.failWrites = true
        val failed = manager.applyTheme("violet-pulse")

        assertTrue(failed is ApplyOutcome.PersistFailed)
        assertEquals("obsidian-cyan", manager.getActiveTheme().id)
        assertEquals("obsidian-cyan", (failed as ApplyOutcome.PersistFailed).previousTheme.id)
    }

    @Test
    fun t011_concurrentApplyRejectsDuplicateInFlightCommit() = runTest {
        val diagnostics = InMemoryThemeDiagnosticsLogger()
        val catalog = BuiltInThemeCatalog(diagnostics)
        val gate = CompletableDeferred<Unit>()
        val repo = FakeThemeRepository(writeGate = gate)
        val manager = ThemeManager(catalog, repo, diagnostics)

        val first = async { manager.applyTheme("obsidian-cyan") }
        testScheduler.runCurrent()

        val second = manager.applyTheme("violet-pulse")
        assertEquals(ApplyOutcome.RejectedInFlight, second)

        gate.complete(Unit)
        val firstResult = first.await()
        assertTrue(firstResult is ApplyOutcome.Success)
        assertEquals("obsidian-cyan", manager.getActiveTheme().id)
        assertEquals(1, repo.writeCount)
    }

    @Test
    fun idempotentApplyOfActiveThemeSucceedsCleanly() = runTest {
        val diagnostics = InMemoryThemeDiagnosticsLogger()
        val catalog = BuiltInThemeCatalog(diagnostics)
        val repo = FakeThemeRepository()
        val manager = ThemeManager(catalog, repo, diagnostics)

        val outcome = manager.applyTheme("liquid-glass")

        assertTrue(outcome is ApplyOutcome.Success)
        assertTrue((outcome as ApplyOutcome.Success).idempotent)
        assertEquals("liquid-glass", manager.getActiveTheme().id)
    }

    @Test
    fun iosIconPackMapperMapsSystemAppsAccuratelyWithoutFalsePositives() {
        assertEquals(IosAppIconKind.APP_STORE, IosIconPackMapper.matchKind("com.android.vending", "Play Store"))
        assertEquals(IosAppIconKind.SAFARI, IosIconPackMapper.matchKind("com.android.chrome", "Chrome"))
        assertEquals(IosAppIconKind.SETTINGS, IosIconPackMapper.matchKind("com.android.settings", "Setelan"))
        assertEquals(IosAppIconKind.MIRAGE, IosIconPackMapper.matchKind("com.mirageui.app.debug", "MIRAGE UI"))
        assertNull(IosIconPackMapper.matchKind("com.whatsapp", "WhatsApp"))
        assertNull(IosIconPackMapper.matchKind("com.random.camerafilter", "Beauty Filter"))
    }
}
