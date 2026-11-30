package com.mirageui.app.theme.data

import com.mirageui.app.theme.model.PersistedThemeRecord

interface ThemeRepository {
    suspend fun readPersistedRecord(): Result<PersistedThemeRecord?>
    suspend fun savePersistedRecord(record: PersistedThemeRecord): Result<Unit>
}
