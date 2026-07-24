package com.neverland.grindcore.data.repository

import com.neverland.grindcore.data.preferences.SettingsDataStore
import com.neverland.grindcore.domain.GlobalSettings
import com.neverland.grindcore.domain.SortDirection
import com.neverland.grindcore.domain.SortMode
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: SettingsDataStore
) {
    val settings: Flow<GlobalSettings> = dataStore.settings

    suspend fun setSortMode(mode: SortMode) = dataStore.setSortMode(mode)
    suspend fun setSortDirection(direction: SortDirection) = dataStore.setSortDirection(direction)
    suspend fun setCloudBackupEnabled(enabled: Boolean) = dataStore.setCloudBackupEnabled(enabled)
    suspend fun setEncryptedLocalExportEnabled(enabled: Boolean) = dataStore.setEncryptedLocalExportEnabled(enabled)
}
