package com.urekadev.kiddytime

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.urekadev.kiddytime.data.repository.KiddyRepository
import com.urekadev.kiddytime.service.ScreenTimeTracker
import com.urekadev.kiddytime.ui.dashboard.ParentDashboardScreen
import com.urekadev.kiddytime.ui.launcher.KidsLauncherScreen
import com.urekadev.kiddytime.ui.theme.KiddyTimeTheme

enum class AppMode {
    KIDS_LAUNCHER,
    PARENT_DASHBOARD
}

class MainActivity : ComponentActivity() {

    private lateinit var screenTimeTracker: ScreenTimeTracker
    private lateinit var repository: KiddyRepository
    private val currentModeState = mutableStateOf(AppMode.PARENT_DASHBOARD)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setShowWhenLocked(true)
        setTurnScreenOn(true)
        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        keyguardManager.requestDismissKeyguard(this, null)

        repository = KiddyRepository.getInstance(this)
        screenTimeTracker = ScreenTimeTracker.getInstance(this)

        updateModeFromIntent(intent)

        setContent {
            KiddyTimeTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val currentMode by currentModeState

                    AnimatedContent(
                        targetState = currentMode,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "AppModeTransition"
                    ) { mode ->
                        when (mode) {
                            AppMode.KIDS_LAUNCHER -> {
                                KidsLauncherScreen(
                                    repository = repository,
                                    screenTimeTracker = screenTimeTracker,
                                    onNavigateToParentSettings = {
                                        currentModeState.value = AppMode.PARENT_DASHBOARD
                                    },
                                    onExitLauncher = {
                                        openSystemHomeChooser()
                                    }
                                )
                            }
                            AppMode.PARENT_DASHBOARD -> {
                                ParentDashboardScreen(
                                    repository = repository,
                                    onExitToKidsMode = {
                                        repository.setKidsModeActive(true)
                                        currentModeState.value = AppMode.KIDS_LAUNCHER
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        updateModeFromIntent(intent)
    }

    private fun updateModeFromIntent(intent: Intent?) {
        val isHomeIntent = intent?.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)
        if (isHomeIntent && ::repository.isInitialized && repository.isKidsModeActive.value) {
            currentModeState.value = AppMode.KIDS_LAUNCHER
        }
    }

    override fun onResume() {
        super.onResume()
        screenTimeTracker.startTracking()
    }

    override fun onPause() {
        super.onPause()
        screenTimeTracker.stopTracking()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (::repository.isInitialized && repository.isKidsModeActive.value) {
            if (repository.isLaunchingApp.value) {
                repository.setLaunchingApp(false)
                return
            }
            val intent = Intent(this, MainActivity::class.java).apply {
                action = Intent.ACTION_MAIN
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
        }
    }

    private fun openSystemHomeChooser() {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to exit launcher", Toast.LENGTH_SHORT).show()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    KiddyTimeTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            KidsLauncherScreen()
        }
    }
}
