package com.mirageui.app.theme.data

import android.content.Context
import android.content.SharedPreferences
import com.mirageui.app.theme.model.PersistedThemeRecord
import com.mirageui.app.theme.model.ThemeSchemaVersion
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Local device persistence behind [ThemeRepository].
 * Executes on [ioDispatcher] and uses synchronous [SharedPreferences.Editor.commit]
 * so callers receive a confirmed write result before updating active theme state (MTH-023 / SEC-04).
 */
class SharedPrefsThemeDataSource(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    prefsName: String = DEFAULT_PREFS_NAME
) : ThemeRepository {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    override suspend fun readPersistedRecord(): Result<PersistedThemeRecord?> =
        withContext(ioDispatcher) {
            try {
                if (!prefs.contains(KEY_ACTIVE_THEME_ID)) {
                    return@withContext Result.success(null)
                }
                val activeId = prefs.getString(KEY_ACTIVE_THEME_ID, null)
                    ?: return@withContext Result.failure(
                        IllegalStateException("Persisted active theme ID is null.")
                    )
                // Upgrade-safe default when migrating from v0.2.0 records that only stored active_theme_id.
                val schemaVersion = if (prefs.contains(KEY_THEME_SCHEMA_VERSION)) {
                    prefs.getInt(KEY_THEME_SCHEMA_VERSION, -1)
                } else {
                    ThemeSchemaVersion.CURRENT
                }
                val updatedAt = prefs.getLong(KEY_UPDATED_AT_EPOCH_MS, 0L)
                val recordVersion = prefs.getInt(KEY_RECORD_VERSION, ThemeSchemaVersion.RECORD_VERSION)

                Result.success(
                    PersistedThemeRecord(
                        activeThemeId = activeId,
                        themeSchemaVersion = schemaVersion,
                        updatedAtEpochMs = updatedAt,
                        recordVersion = recordVersion
                    )
                )
            } catch (ex: Exception) {
                Result.failure(ex)
            }
        }

    override suspend fun savePersistedRecord(record: PersistedThemeRecord): Result<Unit> =
        withContext(ioDispatcher) {
            try {
                val committed = prefs.edit()
                    .putString(KEY_ACTIVE_THEME_ID, record.activeThemeId)
                    .putInt(KEY_THEME_SCHEMA_VERSION, record.themeSchemaVersion)
                    .putLong(KEY_UPDATED_AT_EPOCH_MS, record.updatedAtEpochMs)
                    .putInt(KEY_RECORD_VERSION, record.recordVersion)
                    .commit()

                if (committed) {
                    Result.success(Unit)
                } else {
                    Result.failure(IOException("Storage commit returned false."))
                }
            } catch (ex: Exception) {
                Result.failure(ex)
            }
        }

    companion object {
        const val DEFAULT_PREFS_NAME = "mirage_preferences"
        const val KEY_ACTIVE_THEME_ID = "active_theme_id"
        const val KEY_THEME_SCHEMA_VERSION = "theme_schema_version"
        const val KEY_UPDATED_AT_EPOCH_MS = "updated_at_epoch_ms"
        const val KEY_RECORD_VERSION = "record_version"
    }
}
