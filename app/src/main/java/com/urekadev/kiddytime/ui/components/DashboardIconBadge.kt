package com.urekadev.kiddytime.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person2
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.urekadev.kiddytime.ui.theme.AccentAmber
import com.urekadev.kiddytime.ui.theme.AccentCoral
import com.urekadev.kiddytime.ui.theme.AccentIndigo
import com.urekadev.kiddytime.ui.theme.AccentMint
import com.urekadev.kiddytime.ui.theme.KiddyTimeTheme

@Composable
fun DashboardIconBadge(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color = Color.White,
    badgeSize: Dp = 56.dp,
    iconSize: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(badgeSize),
        shape = CircleShape,
        color = containerColor,
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardIconBadgePreview() {
    KiddyTimeTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            DashboardIconBadge(Icons.Rounded.Person2, AccentCoral)
            Spacer(modifier = Modifier.size(8.dp))
            DashboardIconBadge(Icons.Rounded.Apps, AccentMint)
            Spacer(modifier = Modifier.size(8.dp))
            DashboardIconBadge(Icons.Rounded.Timer, AccentAmber)
            Spacer(modifier = Modifier.size(8.dp))
            DashboardIconBadge(Icons.Rounded.Lock, AccentIndigo)
        }
    }
}
