package com.neverland.grindcore

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.neverland.grindcore.ui.screens.EditSkillScreen
import com.neverland.grindcore.ui.screens.HistoryScreen
import com.neverland.grindcore.ui.screens.HomeScreen
import com.neverland.grindcore.ui.screens.PracticeDialog
import com.neverland.grindcore.ui.screens.SettingsScreen
import com.neverland.grindcore.ui.theme.GrindCoreTheme
import com.neverland.grindcore.ui.viewmodel.PracticeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var pendingPracticeAction by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingPracticeAction = intent?.getStringExtra(EXTRA_PRACTICE_ACTION)
        enableEdgeToEdge()
        setContent {
            GrindCoreTheme(darkTheme = true, dynamicColor = false) {
                val navController = rememberNavController()
                val practiceViewModel: PracticeViewModel = hiltViewModel()
                val practiceState by practiceViewModel.state.collectAsState()
                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        HomeScreen(
                            onAddSkill = { navController.navigate("edit/0") },
                            onEditSkill = { navController.navigate("edit/${it.id}") },
                            onHistory = { skill, subskill ->
                                val route = subskill?.let { "history/${skill.id}?subskillId=${it.id}" } ?: "history/${skill.id}"
                                navController.navigate(route)
                            },
                            onSettings = { navController.navigate("settings") },
                            onPractice = practiceViewModel::start
                        )
                    }
                    composable(
                        route = "edit/{skillId}",
                        arguments = listOf(navArgument("skillId") { type = NavType.LongType })
                    ) {
                        EditSkillScreen(onDone = { navController.popBackStack() })
                    }
                    composable(
                        route = "history/{skillId}?subskillId={subskillId}",
                        arguments = listOf(
                            navArgument("skillId") { type = NavType.LongType },
                            navArgument("subskillId") {
                                type = NavType.LongType
                                defaultValue = 0L
                            }
                        )
                    ) {
                        HistoryScreen(onBack = { navController.popBackStack() })
                    }
                    composable("settings") {
                        SettingsScreen(onBack = { navController.popBackStack() })
                    }
                }

                LaunchedEffect(pendingPracticeAction, practiceState.skill) {
                    if (pendingPracticeAction == ACTION_END_PRACTICE && practiceState.skill != null) {
                        practiceViewModel.requestFinish(fromNotification = true)
                        pendingPracticeAction = null
                    }
                }

                if (practiceState.skill != null) {
                    PracticeDialog(
                        state = practiceState,
                        onRequestFinish = { practiceViewModel.requestFinish() },
                        onResumePractice = practiceViewModel::resumePractice,
                        onFinish = practiceViewModel::finish,
                        onCancel = practiceViewModel::cancel,
                        onKeepPracticeInBackground = { moveTaskToBack(true) },
                        onReturnNotificationFinishToBackground = {
                            practiceViewModel.resumePractice()
                            moveTaskToBack(true)
                        },
                        onScore = practiceViewModel::setScore,
                        onNotes = practiceViewModel::setNotes,
                        onSatisfaction = practiceViewModel::setSatisfaction
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingPracticeAction = intent.getStringExtra(EXTRA_PRACTICE_ACTION)
    }

    companion object {
        const val EXTRA_PRACTICE_ACTION = "practice_action"
        const val ACTION_END_PRACTICE = "end_practice"
    }
}
