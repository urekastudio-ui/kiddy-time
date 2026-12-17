package com.urekadev.kiddytime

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        repository = KiddyRepository.getInstance(this)
        screenTimeTracker = ScreenTimeTracker.getInstance(this)

        setContent {
            KiddyTimeTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var currentMode by rememberSaveable { mutableStateOf(AppMode.KIDS_LAUNCHER) }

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
                                        currentMode = AppMode.PARENT_DASHBOARD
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
                                        currentMode = AppMode.KIDS_LAUNCHER
                                    }
                                )
                            }
                        }
                    }
                }
            }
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
