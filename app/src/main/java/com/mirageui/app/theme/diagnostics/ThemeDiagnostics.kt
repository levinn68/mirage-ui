package com.mirageui.app.theme.diagnostics

enum class ThemeDiagnosticCode {
    CATALOG_LOADED,
    CATALOG_ITEM_SKIPPED,
    CATALOG_FALLBACK_DEFAULT,
    RESTORE_STARTED,
    RESTORE_SUCCESS,
    RESTORE_FALLBACK_MISSING,
    RESTORE_FALLBACK_UNKNOWN_ID,
    RESTORE_FALLBACK_UNSUPPORTED_SCHEMA,
    RESTORE_FALLBACK_CORRUPT,
    RESTORE_REPAIR_SUCCEEDED,
    RESTORE_REPAIR_FAILED,
    APPLY_STARTED,
    APPLY_IDEMPOTENT,
    APPLY_REJECTED_IN_FLIGHT,
    APPLY_VALIDATION_FAILED,
    APPLY_PERSIST_FAILED,
    APPLY_SUCCESS,
    RESET_STARTED,
    RESET_SUCCESS
}

/**
 * Structured, non-sensitive diagnostic event for Theme Engine observability (F-06 / NFR-008).
 */
data class ThemeDiagnosticEvent(
    val code: ThemeDiagnosticCode,
    val timestampEpochMs: Long,
    val themeId: String? = null,
    val detail: String? = null
)

interface ThemeDiagnosticsLogger {
    fun record(code: ThemeDiagnosticCode, themeId: String? = null, detail: String? = null)
    fun events(): List<ThemeDiagnosticEvent>
}

class InMemoryThemeDiagnosticsLogger(
    private val maxEntries: Int = 50,
    private val clock: () -> Long = System::currentTimeMillis
) : ThemeDiagnosticsLogger {

    private val lock = Any()
    private val buffer = ArrayDeque<ThemeDiagnosticEvent>(maxEntries)

    override fun record(code: ThemeDiagnosticCode, themeId: String?, detail: String?) {
        val safeThemeId = themeId?.take(64)?.filter { it.isLetterOrDigit() || it == '-' || it == '_' }
        val safeDetail = detail?.take(120)
        val event = ThemeDiagnosticEvent(
            code = code,
            timestampEpochMs = clock(),
            themeId = safeThemeId,
            detail = safeDetail
        )
        synchronized(lock) {
            if (buffer.size >= maxEntries) {
                buffer.removeFirst()
            }
            buffer.addLast(event)
        }
    }

    override fun events(): List<ThemeDiagnosticEvent> = synchronized(lock) {
        buffer.toList()
    }
}
