package com.neverland.grindcore.focus

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.neverland.grindcore.MainActivity
import com.neverland.grindcore.R

class PracticeForegroundService : Service() {
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "Practice session"
        val startedAtEpochMs = intent?.getLongExtra(EXTRA_STARTED_AT_EPOCH_MS, System.currentTimeMillis())
            ?: System.currentTimeMillis()
        createChannel()
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val endPractice = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(MainActivity.EXTRA_PRACTICE_ACTION, MainActivity.ACTION_END_PRACTICE),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(this, ChannelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("GrindCore practice active")
            .setContentText(title)
            .setOngoing(true)
            .setAutoCancel(false)
            .setWhen(startedAtEpochMs)
            .setUsesChronometer(true)
            .setContentIntent(openApp)
            .addAction(0, "End", endPractice)
            .build()
        runCatching {
            startForeground(NotificationId, notification)
        }.onFailure {
            Log.w("PracticeForegroundService", "Could not show foreground notification.", it)
            stopSelf(startId)
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(ChannelId, "Practice sessions", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    companion object {
        const val EXTRA_TITLE = "title"
        const val EXTRA_STARTED_AT_EPOCH_MS = "started_at_epoch_ms"
        private const val ChannelId = "practice_sessions"
        private const val NotificationId = 4101
    }
}
