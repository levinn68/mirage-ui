package com.mirageui.app.theme.domain

import com.mirageui.app.theme.catalog.ThemeCatalog
import com.mirageui.app.theme.data.ThemeRepository
import com.mirageui.app.theme.diagnostics.ThemeDiagnosticCode
import com.mirageui.app.theme.diagnostics.ThemeDiagnosticsLogger
import com.mirageui.app.theme.model.PersistedThemeRecord
import com.mirageui.app.theme.model.ThemeDefinition
import com.mirageui.app.theme.model.ThemeSchemaVersion
import com.mirageui.app.theme.validation.ThemeValidationResult
import com.mirageui.app.theme.validation.ThemeValidator
import kotlinx.coroutines.sync.Mutex

sealed interface RestoreOutcome {
    data class Restored(val theme: ThemeDefinition) : RestoreOutcome
    data class Fallback(
        val theme: ThemeDefinition,
        val code: ThemeDiagnosticCode,
        val reason: String
    ) : RestoreOutcome
}

sealed interface ApplyOutcome {
    data class Success(val theme: ThemeDefinition, val idempotent: Boolean) : ApplyOutcome
    data object RejectedInFlight : ApplyOutcome
    data class ValidationFailed(val code: ThemeDiagnosticCode, val reason: String) : ApplyOutcome
    data class PersistFailed(
        val previousTheme: ThemeDefinition,
        val code: ThemeDiagnosticCode,
        val reason: String
    ) : ApplyOutcome
}

/**
 * Pure domain coordinator for theme restore, apply, and reset transactions.
 * Enforces single-flight apply, pre-commit validation, confirmed persistence, and safe fallback.
 */
class ThemeManager(
    private val catalog: ThemeCatalog,
    private val repository: ThemeRepository,
    private val diagnostics: ThemeDiagnosticsLogger,
    private val validator: ThemeValidator = ThemeValidator(),
    private val clock: () -> Long = System::currentTimeMillis
) {
    private val applyMutex = Mutex()
    @Volatile
    private var currentActiveTheme: ThemeDefinition = catalog.defaultTheme

    fun getCatalogThemes(): List<ThemeDefinition> = catalog.getThemes()

    fun getDefaultTheme(): ThemeDefinition = catalog.defaultTheme

    fun getActiveTheme(): ThemeDefinition = currentActiveTheme

    suspend fun restoreActiveTheme(): RestoreOutcome {
        diagnostics.record(ThemeDiagnosticCode.RESTORE_STARTED)

        val readResult = repository.readPersistedRecord()
        if (readResult.isFailure) {
            return fallbackToDefault(
                code = ThemeDiagnosticCode.RESTORE_FALLBACK_CORRUPT,
                reason = "Stored theme data could not be read; restored default Liquid Glass.",
                repairStorage = true
            )
        }

        val record = readResult.getOrNull()
        if (record == null) {
            currentActiveTheme = catalog.defaultTheme
            diagnostics.record(
                ThemeDiagnosticCode.RESTORE_FALLBACK_MISSING,
                themeId = currentActiveTheme.id,
                detail = "Fresh install or empty storage; using default Liquid Glass."
            )
            return RestoreOutcome.Fallback(
                theme = currentActiveTheme,
                code = ThemeDiagnosticCode.RESTORE_FALLBACK_MISSING,
                reason = "Default Liquid Glass loaded."
            )
        }

        val knownIds = catalog.getThemes().map { it.id }.toSet()
        return when (val validation = validator.validatePersistedRecord(record, knownIds)) {
            is ThemeValidationResult.Invalid -> {
                fallbackToDefault(
                    code = validation.code,
                    reason = "${validation.reason} Restored default Liquid Glass.",
                    repairStorage = true
                )
            }
            is ThemeValidationResult.Valid -> {
                val resolved = catalog.findById(record.activeThemeId)
                if (resolved == null) {
                    fallbackToDefault(
                        code = ThemeDiagnosticCode.RESTORE_FALLBACK_UNKNOWN_ID,
                        reason = "Stored theme ID was not found; restored default Liquid Glass.",
                        repairStorage = true
                    )
                } else {
                    currentActiveTheme = resolved
                    diagnostics.record(
                        ThemeDiagnosticCode.RESTORE_SUCCESS,
                        themeId = resolved.id,
                        detail = "Restored active theme from device storage."
                    )
                    RestoreOutcome.Restored(resolved)
                }
            }
        }
    }

    suspend fun applyTheme(themeId: String): ApplyOutcome {
        if (!applyMutex.tryLock()) {
            diagnostics.record(
                ThemeDiagnosticCode.APPLY_REJECTED_IN_FLIGHT,
                themeId = themeId,
                detail = "Ignored duplicate apply while another commit is running."
            )
            return ApplyOutcome.RejectedInFlight
        }

        try {
            diagnostics.record(ThemeDiagnosticCode.APPLY_STARTED, themeId = themeId)

            val candidate = catalog.findById(themeId)
            if (candidate == null) {
                diagnostics.record(
                    ThemeDiagnosticCode.APPLY_VALIDATION_FAILED,
                    themeId = themeId,
                    detail = "Requested theme ID does not exist in catalog."
                )
                return ApplyOutcome.ValidationFailed(
                    code = ThemeDiagnosticCode.APPLY_VALIDATION_FAILED,
                    reason = "Selected theme is unavailable in this build."
                )
            }

            when (val validation = validator.validateDefinition(candidate)) {
                is ThemeValidationResult.Invalid -> {
                    diagnostics.record(
                        validation.code,
                        themeId = candidate.id,
                        detail = validation.reason
                    )
                    return ApplyOutcome.ValidationFailed(validation.code, validation.reason)
                }
                is ThemeValidationResult.Valid -> Unit
            }

            val isIdempotent = currentActiveTheme.id == candidate.id
            val record = PersistedThemeRecord(
                activeThemeId = candidate.id,
                themeSchemaVersion = candidate.schemaVersion,
                updatedAtEpochMs = clock(),
                recordVersion = ThemeSchemaVersion.RECORD_VERSION
            )

            val persistResult = repository.savePersistedRecord(record)
            if (persistResult.isFailure) {
                diagnostics.record(
                    ThemeDiagnosticCode.APPLY_PERSIST_FAILED,
                    themeId = candidate.id,
                    detail = "Persistence failed; previous active theme retained."
                )
                return ApplyOutcome.PersistFailed(
                    previousTheme = currentActiveTheme,
                    code = ThemeDiagnosticCode.APPLY_PERSIST_FAILED,
                    reason = "Could not save ${candidate.name}. ${currentActiveTheme.name} remains active."
                )
            }

            currentActiveTheme = candidate
            if (isIdempotent) {
                diagnostics.record(
                    ThemeDiagnosticCode.APPLY_IDEMPOTENT,
                    themeId = candidate.id,
                    detail = "Theme was already active; persistence confirmed."
                )
            } else {
                diagnostics.record(
                    ThemeDiagnosticCode.APPLY_SUCCESS,
                    themeId = candidate.id,
                    detail = "Theme persisted and applied."
                )
            }
            return ApplyOutcome.Success(theme = candidate, idempotent = isIdempotent)
        } finally {
            applyMutex.unlock()
        }
    }

    suspend fun resetToDefault(): ApplyOutcome {
        val defaultId = catalog.defaultTheme.id
        diagnostics.record(ThemeDiagnosticCode.RESET_STARTED, themeId = defaultId)
        val outcome = applyTheme(defaultId)
        if (outcome is ApplyOutcome.Success) {
            diagnostics.record(ThemeDiagnosticCode.RESET_SUCCESS, themeId = defaultId)
        }
        return outcome
    }

    private suspend fun fallbackToDefault(
        code: ThemeDiagnosticCode,
        reason: String,
        repairStorage: Boolean
    ): RestoreOutcome.Fallback {
        val fallback = catalog.defaultTheme
        currentActiveTheme = fallback
        diagnostics.record(code, themeId = fallback.id, detail = reason)

        if (repairStorage) {
            val repairRecord = PersistedThemeRecord(
                activeThemeId = fallback.id,
                themeSchemaVersion = fallback.schemaVersion,
                updatedAtEpochMs = clock(),
                recordVersion = ThemeSchemaVersion.RECORD_VERSION
            )
            val repaired = repository.savePersistedRecord(repairRecord)
            if (repaired.isSuccess) {
                diagnostics.record(ThemeDiagnosticCode.RESTORE_REPAIR_SUCCEEDED, themeId = fallback.id)
            } else {
                diagnostics.record(ThemeDiagnosticCode.RESTORE_REPAIR_FAILED, themeId = fallback.id)
            }
        }

        return RestoreOutcome.Fallback(theme = fallback, code = code, reason = reason)
    }
}
