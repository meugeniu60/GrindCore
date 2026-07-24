package com.neverland.grindcore.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.neverland.grindcore.domain.GlobalSettings
import com.neverland.grindcore.domain.SortDirection
import com.neverland.grindcore.domain.SortMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore("global_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val sortModeKey = stringPreferencesKey("sort_mode")
    private val sortDirectionKey = stringPreferencesKey("sort_direction")
    private val cloudBackupKey = booleanPreferencesKey("cloud_backup_enabled")
    private val encryptedExportKey = booleanPreferencesKey("encrypted_export_enabled")

    val settings: Flow<GlobalSettings> = context.settingsDataStore.data.map { prefs ->
        GlobalSettings(
            sortMode = prefs[sortModeKey]?.let(SortMode::valueOf) ?: SortMode.LastUsed,
            sortDirection = prefs[sortDirectionKey]?.let(SortDirection::valueOf) ?: SortDirection.Descending,
            cloudBackupEnabled = prefs[cloudBackupKey] ?: false,
            encryptedLocalExportEnabled = prefs[encryptedExportKey] ?: true
        )
    }

    suspend fun setSortMode(mode: SortMode) {
        context.settingsDataStore.edit { it[sortModeKey] = mode.name }
    }

    suspend fun setSortDirection(direction: SortDirection) {
        context.settingsDataStore.edit { it[sortDirectionKey] = direction.name }
    }

    suspend fun setCloudBackupEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[cloudBackupKey] = enabled }
    }

    suspend fun setEncryptedLocalExportEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[encryptedExportKey] = enabled }
    }
}

