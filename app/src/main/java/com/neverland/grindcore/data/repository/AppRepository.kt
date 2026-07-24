package com.neverland.grindcore.data.repository

import android.content.Context
import android.content.Intent
import android.os.Build
import android.content.pm.PackageManager
import com.neverland.grindcore.domain.InstalledApp
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun launcherApps(): List<InstalledApp> {
        val packageManager = context.packageManager
        val apps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getInstalledApplications(0)
        }
        return apps
            .asSequence()
            .filter { it.packageName != context.packageName }
            .map { app ->
                InstalledApp(
                    packageName = app.packageName,
                    label = app.loadLabel(packageManager).toString()
                )
            }
            .filter { it.label.isNotBlank() }
            .filterNot { it.label.startsWith("com.", ignoreCase = true) }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun launchIntent(packageName: String): Intent? {
        return context.packageManager.getLaunchIntentForPackage(packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
