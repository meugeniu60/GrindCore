package com.neverland.grindcore.focus

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.neverland.grindcore.domain.BlockingLevel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.practiceDataStore by preferencesDataStore("active_practice")

data class ActivePractice(
    val active: Boolean,
    val skillId: Long,
    val title: String,
    val blockingLevel: BlockingLevel,
    val allowedPackages: Set<String>
)

@Singleton
class ActivePracticeStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val activeKey = booleanPreferencesKey("active")
    private val skillIdKey = longPreferencesKey("skill_id")
    private val titleKey = stringPreferencesKey("title")
    private val blockingKey = stringPreferencesKey("blocking")
    private val packagesKey = stringPreferencesKey("packages")

    val activePractice: Flow<ActivePractice> = context.practiceDataStore.data.map { prefs ->
        ActivePractice(
            active = prefs[activeKey] ?: false,
            skillId = prefs[skillIdKey] ?: 0L,
            title = prefs[titleKey].orEmpty(),
            blockingLevel = prefs[blockingKey]?.let(BlockingLevel::fromStored) ?: BlockingLevel.Off,
            allowedPackages = prefs[packagesKey]?.split("|")?.filter { it.isNotBlank() }?.toSet().orEmpty()
        )
    }

    suspend fun start(skillId: Long, title: String, blockingLevel: BlockingLevel, allowedPackages: Set<String>) {
        context.practiceDataStore.edit {
            it[activeKey] = true
            it[skillIdKey] = skillId
            it[titleKey] = title
            it[blockingKey] = blockingLevel.name
            it[packagesKey] = allowedPackages.joinToString("|")
        }
    }

    suspend fun stop() {
        context.practiceDataStore.edit { it.clear() }
    }
}
