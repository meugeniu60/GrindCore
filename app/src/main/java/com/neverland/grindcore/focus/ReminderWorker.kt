package com.neverland.grindcore.focus

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.neverland.grindcore.data.local.GrindCoreDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dao: GrindCoreDao
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val now = System.currentTimeMillis()
        dao.dueReminders(now).forEach { reminder ->
            dao.updateReminder(reminder.copy(deliveredAtEpochMs = now))
        }
        return Result.success()
    }
}

