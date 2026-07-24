package com.neverland.grindcore.focus

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.neverland.grindcore.MainActivity
import com.neverland.grindcore.domain.BlockingLevel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class GrindCoreAccessibilityService : AccessibilityService() {
    @Inject lateinit var activePracticeStore: ActivePracticeStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString() ?: return
        scope.launch {
            val active = activePracticeStore.activePractice.first()
            if (!active.active || active.blockingLevel == BlockingLevel.Off) return@launch
            val shouldBringPracticeToFront = when (active.blockingLevel) {
                BlockingLevel.Off -> false
                BlockingLevel.AppOnly -> packageName != applicationContext.packageName
                BlockingLevel.IgnoreList -> packageName != applicationContext.packageName &&
                    packageName !in active.allowedPackages
                BlockingLevel.BlockList -> packageName in active.allowedPackages
            }
            if (shouldBringPracticeToFront) {
                bringPracticeToFront()
            }
        }
    }

    override fun onInterrupt() = Unit

    private fun bringPracticeToFront() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        )
    }
}
