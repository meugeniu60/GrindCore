package com.neverland.grindcore.focus

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.neverland.grindcore.domain.BlockingLevel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FocusController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val activePracticeStore: ActivePracticeStore
) {
    suspend fun start(skillId: Long, title: String, blockingLevel: BlockingLevel, allowedPackages: Set<String>, startedAtEpochMs: Long) {
        activePracticeStore.start(skillId, title, blockingLevel, allowedPackages)
        val intent = Intent(context, PracticeForegroundService::class.java)
            .putExtra(PracticeForegroundService.EXTRA_TITLE, title)
            .putExtra(PracticeForegroundService.EXTRA_STARTED_AT_EPOCH_MS, startedAtEpochMs)
        ContextCompat.startForegroundService(context, intent)
    }

    suspend fun stop() {
        activePracticeStore.stop()
        context.stopService(Intent(context, PracticeForegroundService::class.java))
    }
}
