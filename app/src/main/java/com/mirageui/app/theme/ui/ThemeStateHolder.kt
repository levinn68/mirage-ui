package com.mirageui.app.theme.ui

import com.mirageui.app.theme.diagnostics.ThemeDiagnosticCode
import com.mirageui.app.theme.diagnostics.ThemeDiagnosticEvent
import com.mirageui.app.theme.diagnostics.ThemeDiagnosticsLogger
import com.mirageui.app.theme.domain.ApplyOutcome
import com.mirageui.app.theme.domain.RestoreOutcome
import com.mirageui.app.theme.domain.ThemeManager
import com.mirageui.app.theme.model.ThemeDefinition
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MirageTab(val label: String) {
    OVERVIEW("Home"),
    STUDIO("Theme Studio"),
    SETTINGS("Settings")
}

enum class CatalogState {
    LOADING,
    READY,
    EMPTY,
    FAILED
}

sealed interface RestoreState {
    data object Restoring : RestoreState
    data object Restored : RestoreState
    data class Fallback(val reason: String, val code: ThemeDiagnosticCode) : RestoreState
}

sealed interface ApplyState {
    data object Idle : ApplyState
    data object Applying : ApplyState
    data class Success(val message: String, val idempotent: Boolean = false) : ApplyState
    data class Failure(val message: String, val code: ThemeDiagnosticCode, val canRetry: Boolean) : ApplyState
}

data class ThemeUiState(
    val catalogState: CatalogState = CatalogState.LOADING,
    val themes: List<ThemeDefinition> = emptyList(),
    val activeTheme: ThemeDefinition,
    val selectedThemeId: String,
    val applyState: ApplyState = ApplyState.Idle,
    val restoreState: RestoreState = RestoreState.Restoring,
    val activeTab: MirageTab = MirageTab.STUDIO,
    val diagnostics: List<ThemeDiagnosticEvent> = emptyList()
) {
    val selectedTheme: ThemeDefinition?
        get() = themes.firstOrNull { it.id == selectedThemeId }

    val isSelectedThemeActive: Boolean
        get() = selectedThemeId == activeTheme.id

    val isApplying: Boolean
        get() = applyState is ApplyState.Applying
}

/**
 * Central state holder enforcing PRD invariants:
 * - selectedThemeId and activeTheme are strictly independent.
 * - selectTheme() never writes storage or mutates activeTheme.
 * - activeTheme changes only after ThemeManager reports confirmed persistence success.
 */
class ThemeStateHolder(
    private val themeManager: ThemeManager,
    private val diagnostics: ThemeDiagnosticsLogger,
    private val scope: CoroutineScope
) {
    private val defaultTheme = themeManager.getDefaultTheme()

    private val _uiState = MutableStateFlow(
        ThemeUiState(
            catalogState = CatalogState.LOADING,
            themes = themeManager.getCatalogThemes(),
            activeTheme = defaultTheme,
            selectedThemeId = defaultTheme.id,
            diagnostics = diagnostics.events()
        )
    )
    val uiState: StateFlow<ThemeUiState> = _uiState.asStateFlow()

    fun restoreOnLaunch() {
        scope.launch {
            val catalogThemes = themeManager.getCatalogThemes()
            val catalogStatus = if (catalogThemes.isEmpty()) CatalogState.EMPTY else CatalogState.READY

            when (val outcome = themeManager.restoreActiveTheme()) {
                is RestoreOutcome.Restored -> {
                    _uiState.update {
                        it.copy(
                            catalogState = catalogStatus,
                            themes = catalogThemes,
                            activeTheme = outcome.theme,
                            selectedThemeId = outcome.theme.id,
                            restoreState = RestoreState.Restored,
                            diagnostics = diagnostics.events()
                        )
                    }
                }
                is RestoreOutcome.Fallback -> {
                    _uiState.update {
                        it.copy(
                            catalogState = catalogStatus,
                            themes = catalogThemes,
                            activeTheme = outcome.theme,
                            selectedThemeId = outcome.theme.id,
                            restoreState = RestoreState.Fallback(outcome.reason, outcome.code),
                            diagnostics = diagnostics.events()
                        )
                    }
                }
            }
        }
    }

    fun selectTab(tab: MirageTab) {
        _uiState.update { it.copy(activeTab = tab, diagnostics = diagnostics.events()) }
    }

    /**
     * Preview-only selection (MTH-003 / MTH-012): never touches active theme or storage.
     */
    fun selectTheme(themeId: String) {
        _uiState.update { state ->
            val nextApplyState = if (state.applyState is ApplyState.Applying) {
                state.applyState
            } else {
                ApplyState.Idle
            }
            state.copy(
                selectedThemeId = themeId,
                applyState = nextApplyState
            )
        }
    }

    fun applySelectedTheme() {
        val targetId = _uiState.value.selectedThemeId
        applyThemeById(targetId)
    }

    /**
     * Explicit 1-tap apply used by Dynamic Island / Control Center quick theme switcher.
     */
    fun applyThemeQuick(themeId: String) {
        selectTheme(themeId)
        applyThemeById(themeId)
    }

    fun retryApply() {
        applySelectedTheme()
    }

    fun resetToDefault() {
        if (_uiState.value.isApplying) return
        scope.launch {
            _uiState.update { it.copy(applyState = ApplyState.Applying) }
            when (val outcome = themeManager.resetToDefault()) {
                is ApplyOutcome.Success -> {
                    _uiState.update {
                        it.copy(
                            activeTheme = outcome.theme,
                            selectedThemeId = outcome.theme.id,
                            applyState = ApplyState.Success(
                                message = if (outcome.idempotent) {
                                    "${outcome.theme.name} is already the active default theme."
                                } else {
                                    "Reset to ${outcome.theme.name} and saved on this device."
                                },
                                idempotent = outcome.idempotent
                            ),
                            diagnostics = diagnostics.events()
                        )
                    }
                }
                is ApplyOutcome.RejectedInFlight -> {
                    _uiState.update { it.copy(diagnostics = diagnostics.events()) }
                }
                is ApplyOutcome.ValidationFailed -> {
                    _uiState.update {
                        it.copy(
                            applyState = ApplyState.Failure(
                                message = outcome.reason,
                                code = outcome.code,
                                canRetry = false
                            ),
                            diagnostics = diagnostics.events()
                        )
                    }
                }
                is ApplyOutcome.PersistFailed -> {
                    _uiState.update {
                        it.copy(
                            activeTheme = outcome.previousTheme,
                            applyState = ApplyState.Failure(
                                message = outcome.reason,
                                code = outcome.code,
                                canRetry = true
                            ),
                            diagnostics = diagnostics.events()
                        )
                    }
                }
            }
        }
    }

    private fun applyThemeById(themeId: String) {
        if (_uiState.value.isApplying) return
        scope.launch {
            _uiState.update { it.copy(applyState = ApplyState.Applying) }
            when (val outcome = themeManager.applyTheme(themeId)) {
                is ApplyOutcome.Success -> {
                    _uiState.update {
                        it.copy(
                            activeTheme = outcome.theme,
                            selectedThemeId = outcome.theme.id,
                            applyState = ApplyState.Success(
                                message = if (outcome.idempotent) {
                                    "${outcome.theme.name} is already active on this device."
                                } else {
                                    "${outcome.theme.name} applied and saved on this device."
                                },
                                idempotent = outcome.idempotent
                            ),
                            diagnostics = diagnostics.events()
                        )
                    }
                }
                is ApplyOutcome.RejectedInFlight -> {
                    _uiState.update { it.copy(diagnostics = diagnostics.events()) }
                }
                is ApplyOutcome.ValidationFailed -> {
                    _uiState.update {
                        it.copy(
                            applyState = ApplyState.Failure(
                                message = outcome.reason,
                                code = outcome.code,
                                canRetry = false
                            ),
                            diagnostics = diagnostics.events()
                        )
                    }
                }
                is ApplyOutcome.PersistFailed -> {
                    _uiState.update {
                        it.copy(
                            activeTheme = outcome.previousTheme,
                            applyState = ApplyState.Failure(
                                message = outcome.reason,
                                code = outcome.code,
                                canRetry = true
                            ),
                            diagnostics = diagnostics.events()
                        )
                    }
                }
            }
        }
    }
}
