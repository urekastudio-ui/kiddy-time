package com.urekadev.kiddytime.ui.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.urekadev.kiddytime.data.model.ChildProfile
import com.urekadev.kiddytime.data.repository.KiddyRepository
import com.urekadev.kiddytime.service.ScreenTimeTracker
import com.urekadev.kiddytime.ui.components.PinDialog
import com.urekadev.kiddytime.ui.components.SessionRestOverlay
import com.urekadev.kiddytime.ui.components.TimeLimitReachedOverlay
import com.urekadev.kiddytime.ui.theme.KiddyTimeTheme

data class DisplayAppItem(
    val packageName: String,
    val label: String,
    val iconDrawable: Drawable? = null,
    val category: String = "App"
)

@Composable
fun KidsLauncherScreen(
    repository: KiddyRepository = KiddyRepository.getInstance(LocalContext.current),
    screenTimeTracker: ScreenTimeTracker = ScreenTimeTracker.getInstance(LocalContext.current),
    onNavigateToParentSettings: () -> Unit = {},
    onExitLauncher: () -> Unit = {}
) {
    val context = LocalContext.current
    val activeProfile by repository.activeProfile.collectAsState()
    val isLimitReached by screenTimeTracker.isLimitReachedState.collectAsState()
    val isRestRequired by screenTimeTracker.isRestRequiredState.collectAsState()

    var showPinDialog by remember { mutableStateOf(false) }
    var showParentMenuSheet by remember { mutableStateOf(false) }
    var displayApps by remember { mutableStateOf<List<DisplayAppItem>>(emptyList()) }

    // Calculate remaining screen time
    val profile = activeProfile
    val dailyLimit = profile?.let { repository.getTodayLimit(it) } ?: 60
    val usedMinutes = profile?.usedMinutesToday ?: 0
    val remainingMinutes = (dailyLimit - usedMinutes).coerceAtLeast(0)
    val progressRatio = if (dailyLimit > 0) {
        (remainingMinutes.toFloat() / dailyLimit.toFloat()).coerceIn(0f, 1f)
    } else 1f

    val animatedProgress by animateFloatAsState(
        targetValue = progressRatio,
        label = "time_progress"
    )

    // Load installed & whitelisted apps
    LaunchedEffect(profile, repository.whitelistedApps.collectAsState().value) {
        val pm = context.packageManager
        val allowedPkgs = profile?.whitelistedPackages ?: emptySet()
        val globalApps = repository.whitelistedApps.value

        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = try {
            pm.queryIntentActivities(intent, 0)
        } catch (e: Exception) {
            emptyList()
        }

        val appList = mutableListOf<DisplayAppItem>()

        for (info in resolveInfos) {
            val pkg = info.activityInfo.packageName
            val isWhitelisted = allowedPkgs.contains(pkg) ||
                    globalApps.any { it.packageName == pkg && it.isAllowed } ||
                    pkg == context.packageName

            if (isWhitelisted) {
                val label = info.loadLabel(pm).toString()
                val icon = try {
                    info.loadIcon(pm)
                } catch (e: Exception) {
                    null
                }
                appList.add(DisplayAppItem(pkg, label, icon))
            }
        }

        if (appList.isEmpty()) {
            globalApps.filter { it.isAllowed }.forEach { app ->
                val icon = try {
                    pm.getApplicationIcon(app.packageName)
                } catch (e: Exception) {
                    null
                }
                appList.add(DisplayAppItem(app.packageName, app.appName, icon, app.category))
            }
        }

        displayApps = appList
    }

    val launcherBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFE0F7FA), // Light Cyan
            Color(0xFFFFF9C4), // Light Yellow
            Color(0xFFFCE4EC)  // Light Pink
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = launcherBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // --- TOP HEADER ---
            HeaderSection(
                profile = profile,
                remainingMinutes = remainingMinutes,
                progress = animatedProgress,
                onLockClick = { showPinDialog = true }
            )

            // --- APP GRID SECTION ---
            if (displayApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No apps approved yet!\nAsk a parent to add apps.",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 100.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(displayApps) { app ->
                        AppGridTile(
                            app = app,
                            onClick = {
                                if (remainingMinutes <= 0) {
                                    Toast.makeText(context, "Screen time is up!", Toast.LENGTH_SHORT).show()
                                } else {
                                    launchPackage(context, app.packageName, onNavigateToParentSettings)
                                }
                            }
                        )
                    }
                }
            }
        }

        // --- SESSION REST OVERLAY ---
        if (isRestRequired) {
            SessionRestOverlay(
                childProfile = profile,
                onResumePlay = {
                    screenTimeTracker.resetSessionRest()
                }
            )
        }

        // --- TIME LIMIT REACHED OVERLAY ---
        if (remainingMinutes <= 0 || isLimitReached) {
            TimeLimitReachedOverlay(
                childProfile = profile,
                onGrantExtraTime = { extraMins ->
                    profile?.let { p ->
                        repository.addExtraMinutes(p.id, extraMins)
                        screenTimeTracker.checkAndResetLimitState(repository.activeProfile.value)
                        Toast.makeText(context, "Granted +$extraMins mins!", Toast.LENGTH_SHORT).show()
                    }
                },
                onResetLimit = {
                    profile?.let { p ->
                        repository.resetDailyTimeUsage(p.id)
                        screenTimeTracker.checkAndResetLimitState(repository.activeProfile.value)
                        Toast.makeText(context, "Daily time limit reset!", Toast.LENGTH_SHORT).show()
                    }
                },
                onOpenParentSettings = onNavigateToParentSettings
            )
        }

        // --- PIN DIALOG ---
        if (showPinDialog) {
            PinDialog(
                onPinVerified = {
                    showPinDialog = false
                    showParentMenuSheet = true
                },
                onDismiss = { showPinDialog = false },
                title = "Parent Authorization",
                subtitle = "Enter PIN to access parent controls"
            )
        }

        // --- PARENT ACTION MENU SHEET ---
        AnimatedVisibility(
            visible = showParentMenuSheet,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
        ) {
            ParentActionMenuDialog(
                onDismiss = { showParentMenuSheet = false },
                onNavigateToParentSettings = {
                    showParentMenuSheet = false
                    onNavigateToParentSettings()
                },
                onExitLauncher = {
                    showParentMenuSheet = false
                    onExitLauncher()
                },
                onGrantExtraTime = { mins ->
                    profile?.let { p ->
                        repository.addExtraMinutes(p.id, mins)
                        screenTimeTracker.checkAndResetLimitState(repository.activeProfile.value)
                        Toast.makeText(context, "Granted +$mins mins extra!", Toast.LENGTH_SHORT).show()
                    }
                    showParentMenuSheet = false
                },
                onResetTodayLimit = {
                    profile?.let { p ->
                        repository.resetDailyTimeUsage(p.id)
                        screenTimeTracker.checkAndResetLimitState(repository.activeProfile.value)
                        Toast.makeText(context, "Reset today's screen time!", Toast.LENGTH_SHORT).show()
                    }
                    showParentMenuSheet = false
                }
            )
        }
    }
}

@Composable
private fun HeaderSection(
    profile: ChildProfile?,
    remainingMinutes: Int,
    progress: Float,
    onLockClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(getAvatarColor(profile?.avatarIcon ?: "")),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = getAvatarEmoji(profile?.avatarIcon ?: ""),
                            fontSize = 28.sp
                        )
                    }

                    Column {
                        Text(
                            text = profile?.name ?: "Kiddo",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            ),
                            color = Color(0xFF263238)
                        )
                        Text(
                            text = "Kiddy Time Space 🚀",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF78909C)
                        )
                    }
                }

                IconButton(
                    onClick = onLockClick,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Parent Lock & Settings",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = if (remainingMinutes > 15) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Screen Time Remaining",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = Color(0xFF455A64)
                    )
                }

                Text(
                    text = if (remainingMinutes > 0) "$remainingMinutes mins left" else "Limit Reached!",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (remainingMinutes > 15) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = when {
                    progress > 0.3f -> Color(0xFF4CAF50)
                    progress > 0.1f -> Color(0xFFFFB300)
                    else -> Color(0xFFE53935)
                },
                trackColor = Color(0xFFECEFF1)
            )
        }
    }
}

@Composable
private fun AppGridTile(
    app: DisplayAppItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                if (app.iconDrawable != null) {
                    val bitmap = remember(app.packageName) {
                        try {
                            app.iconDrawable.toBitmap().asImageBitmap()
                        } catch (e: Exception) {
                            null
                        }
                    }
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = app.label,
                            modifier = Modifier.size(48.dp)
                        )
                    } else {
                        FallbackAppIcon(app)
                    }
                } else {
                    FallbackAppIcon(app)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = app.label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                ),
                color = Color(0xFF37474F),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FallbackAppIcon(app: DisplayAppItem) {
    Icon(
        imageVector = Icons.Rounded.Star,
        contentDescription = app.label,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(36.dp)
    )
}

@Composable
private fun ParentActionMenuDialog(
    onDismiss: () -> Unit,
    onNavigateToParentSettings: () -> Unit,
    onExitLauncher: () -> Unit,
    onGrantExtraTime: (minutes: Int) -> Unit,
    onResetTodayLimit: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Parent Dashboard Controls 🛡️",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNavigateToParentSettings,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(imageVector = Icons.Rounded.Settings, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Parent Settings")
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onGrantExtraTime(15) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.AddAlarm, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+15m")
                }

                Button(
                    onClick = { onGrantExtraTime(30) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.AddAlarm, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+30m")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onResetTodayLimit,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reset Screen Time Usage")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onExitLauncher,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(imageVector = Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Exit Kids Launcher")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Close Menu")
            }
        }
    }
}

private fun launchPackage(
    context: Context,
    packageName: String,
    onNavigateToParentSettings: () -> Unit
) {
    if (packageName == context.packageName) {
        onNavigateToParentSettings()
        return
    }

    val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
    if (launchIntent != null) {
        try {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not launch app", Toast.LENGTH_SHORT).show()
        }
    } else {
        Toast.makeText(context, "App not installed on device", Toast.LENGTH_SHORT).show()
    }
}

private fun getAvatarEmoji(avatarKey: String): String {
    return when (avatarKey) {
        "avatar_bear" -> "🐻"
        "avatar_bunny" -> "🐰"
        "avatar_dino" -> "🦖"
        "avatar_star" -> "⭐️"
        "avatar_cat" -> "🐱"
        "avatar_robot" -> "🤖"
        "avatar_lion" -> "🦁"
        else -> "👧"
    }
}

private fun getAvatarColor(avatarKey: String): Color {
    return when (avatarKey) {
        "avatar_bear" -> Color(0xFFFFCC80)
        "avatar_bunny" -> Color(0xFFF8BBD0)
        "avatar_dino" -> Color(0xFFC8E6C9)
        "avatar_star" -> Color(0xFFFFF59D)
        "avatar_cat" -> Color(0xFFE1BEE7)
        "avatar_robot" -> Color(0xFFB3E5FC)
        "avatar_lion" -> Color(0xFFFFE0B2)
        else -> Color(0xFFFFD180)
    }
}

@Preview(showBackground = true)
@Composable
fun KidsLauncherScreenPreview() {
    KiddyTimeTheme {
        KidsLauncherScreen()
    }
}
