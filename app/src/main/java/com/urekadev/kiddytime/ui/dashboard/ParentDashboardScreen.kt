package com.urekadev.kiddytime.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.urekadev.kiddytime.data.repository.KiddyRepository
import com.urekadev.kiddytime.ui.components.DashboardIconBadge
import com.urekadev.kiddytime.ui.theme.AccentAmber
import com.urekadev.kiddytime.ui.theme.AccentCoral
import com.urekadev.kiddytime.ui.theme.AccentIndigo
import com.urekadev.kiddytime.ui.theme.AccentMint
import com.urekadev.kiddytime.ui.theme.AccentSkyBlue
import com.urekadev.kiddytime.ui.theme.KiddyTimeTheme

enum class DashboardNavigationTab(
    val title: String,
    val icon: ImageVector,
    val badgeContainerColor: Color,
    val badgeContentColor: Color
) {
    PROFILES(
        title = "Profiles",
        icon = Icons.Rounded.AccountCircle,
        badgeContainerColor = AccentCoral,
        badgeContentColor = Color.White
    ),
    WHITELIST(
        title = "Whitelist",
        icon = Icons.Rounded.Apps,
        badgeContainerColor = AccentMint,
        badgeContentColor = Color.White
    ),
    SCREEN_TIME(
        title = "Screen Time",
        icon = Icons.Rounded.Timer,
        badgeContainerColor = AccentAmber,
        badgeContentColor = Color.White
    ),
    SECURITY(
        title = "Security",
        icon = Icons.Rounded.Shield,
        badgeContainerColor = AccentIndigo,
        badgeContentColor = Color.White
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentDashboardScreen(
    repository: KiddyRepository = KiddyRepository.getInstance(LocalContext.current),
    onExitToKidsMode: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(DashboardNavigationTab.PROFILES) }
    val activeProfile by repository.activeProfile.collectAsState()
    val isDark = isSystemInDarkTheme()

    // Background gradient adapted for Light & Dark mode
    val joyfulGradient = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0F172A),
                Color(0xFF1E293B),
                Color(0xFF0F172A)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFE3F2FD), // Sky Blue
                Color(0xFFF3E5F5), // Soft Lavender
                Color(0xFFFFF9C4), // Sunny Yellow
                Color(0xFFE8F5E9)  // Mint Green
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(joyfulGradient)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedScreen = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                DashboardIconBadge(
                                    icon = Icons.Rounded.Shield,
                                    containerColor = AccentSkyBlue,
                                    contentColor = Color.White,
                                    badgeSize = 40.dp,
                                    iconSize = 22.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Parent Dashboard",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    activeProfile?.let { profile ->
                                        Text(
                                            text = "Active: ${profile.name}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AccentSkyBlue,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        },
                        actions = {
                            OutlinedButton(
                                onClick = {
                                    repository.setKidsModeActive(true)
                                    onExitToKidsMode()
                                },
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RocketLaunch,
                                    contentDescription = "Activate Kids Mode",
                                    modifier = Modifier.size(18.dp),
                                    tint = AccentSkyBlue
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Activate Kids Mode",
                                    color = AccentSkyBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                },
                bottomBar = {
                    if (!isExpandedScreen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                            tonalElevation = 8.dp
                        ) {
                            DashboardNavigationTab.entries.forEach { tab ->
                                val isSelected = selectedTab == tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { selectedTab = tab },
                                    icon = {
                                        DashboardIconBadge(
                                            icon = tab.icon,
                                            containerColor = if (isSelected) tab.badgeContainerColor else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (isSelected) tab.badgeContentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                            badgeSize = if (isSelected) 40.dp else 34.dp,
                                            iconSize = if (isSelected) 22.dp else 18.dp
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.title,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) tab.badgeContainerColor else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = Color.Transparent
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isExpandedScreen) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                            header = {
                                Spacer(modifier = Modifier.height(16.dp))
                                DashboardIconBadge(
                                    icon = Icons.Rounded.Shield,
                                    containerColor = AccentSkyBlue,
                                    contentColor = Color.White,
                                    badgeSize = 48.dp,
                                    iconSize = 26.dp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        ) {
                            DashboardNavigationTab.entries.forEach { tab ->
                                val isSelected = selectedTab == tab
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = { selectedTab = tab },
                                    icon = {
                                        DashboardIconBadge(
                                            icon = tab.icon,
                                            containerColor = if (isSelected) tab.badgeContainerColor else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (isSelected) tab.badgeContentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                            badgeSize = if (isSelected) 44.dp else 36.dp,
                                            iconSize = if (isSelected) 24.dp else 20.dp
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.title,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) tab.badgeContainerColor else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        indicatorColor = Color.Transparent
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "TabTransition"
                        ) { tab ->
                            when (tab) {
                                DashboardNavigationTab.PROFILES -> ProfileManagementScreen(repository)
                                DashboardNavigationTab.WHITELIST -> AppWhitelistScreen(repository)
                                DashboardNavigationTab.SCREEN_TIME -> ScreenTimeSettingsScreen(repository)
                                DashboardNavigationTab.SECURITY -> SecuritySettingsScreen(repository)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Phone Light", device = Devices.PHONE, showBackground = true)
@Composable
fun ParentDashboardPhoneLightPreview() {
    KiddyTimeTheme(darkTheme = false) {
        ParentDashboardScreen()
    }
}

@Preview(name = "Phone Dark", device = Devices.PHONE, showBackground = true)
@Composable
fun ParentDashboardPhoneDarkPreview() {
    KiddyTimeTheme(darkTheme = true) {
        ParentDashboardScreen()
    }
}

@Preview(name = "Tablet Expanded", device = Devices.TABLET, showBackground = true)
@Composable
fun ParentDashboardTabletPreview() {
    KiddyTimeTheme {
        ParentDashboardScreen()
    }
}
