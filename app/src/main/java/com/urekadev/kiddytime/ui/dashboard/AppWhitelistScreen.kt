package com.urekadev.kiddytime.ui.dashboard

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.urekadev.kiddytime.data.model.WhitelistedApp
import com.urekadev.kiddytime.data.repository.KiddyRepository
import com.urekadev.kiddytime.ui.theme.KiddyTimeTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class InstalledAppItem(
    val packageName: String,
    val appName: String,
    val iconDrawable: Drawable?,
    val category: String,
    val isSystemApp: Boolean
)

val CategoryList = listOf("All", "Games", "Education", "Media", "Utility", "Other")

@Composable
fun AppWhitelistScreen(
    repository: KiddyRepository = KiddyRepository.getInstance(LocalContext.current)
) {
    val context = LocalContext.current
    val activeProfile by repository.activeProfile.collectAsState()
    val globalApps by repository.whitelistedApps.collectAsState()

    var installedApps by remember { mutableStateOf<List<InstalledAppItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    // Query installed applications on Dispatchers.IO
    LaunchedEffect(Unit) {
        isLoading = true
        withContext(Dispatchers.IO) {
            val apps = queryInstalledApps(context)
            installedApps = apps
        }
        isLoading = false
    }

    val activeWhitelistedPackages = activeProfile?.whitelistedPackages ?: emptySet()

    // Filter apps based on search query and category
    val filteredApps = remember(installedApps, searchQuery, selectedCategory, activeWhitelistedPackages) {
        installedApps.filter { app ->
            val matchesSearch = searchQuery.isBlank() ||
                    app.appName.contains(searchQuery, ignoreCase = true) ||
                    app.packageName.contains(searchQuery, ignoreCase = true)

            val matchesCategory = when (selectedCategory) {
                "All" -> true
                else -> app.category.equals(selectedCategory, ignoreCase = true)
            }

            matchesSearch && matchesCategory
        }
    }

    val totalWhitelistedCount = installedApps.count { activeWhitelistedPackages.contains(it.packageName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        // Title and Whitelisted Count Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "App Whitelist",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Control allowed apps for profile: ${activeProfile?.name ?: "All"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.padding(4.dp)
            ) {
                Text(
                    text = "$totalWhitelistedCount / ${installedApps.size} Allowed",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search installed apps...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search"
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = "Clear"
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Category Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(CategoryList) { category ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = category },
                    label = { Text(category) },
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LinearProgressIndicator(modifier = Modifier.width(180.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Scanning device applications...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No apps found matching filter",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    val isAllowed = activeWhitelistedPackages.contains(app.packageName)
                    AppItemRow(
                        app = app,
                        isWhitelisted = isAllowed,
                        onToggle = { allowed ->
                            repository.toggleAppWhitelisted(app.packageName, allowed)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AppItemRow(
    app: InstalledAppItem,
    isWhitelisted: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isWhitelisted) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App Icon
            if (app.iconDrawable != null) {
                val bitmap = remember(app.iconDrawable) {
                    try {
                        app.iconDrawable.toBitmap(64, 64).asImageBitmap()
                    } catch (e: Exception) {
                        null
                    }
                }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = app.appName,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    DefaultAppIcon()
                }
            } else {
                DefaultAppIcon()
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = app.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = isWhitelisted,
                onCheckedChange = onToggle
            )
        }
    }
}

@Composable
fun DefaultAppIcon() {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Android,
            contentDescription = "App Icon",
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}

private fun queryInstalledApps(context: Context): List<InstalledAppItem> {
    val pm = context.packageManager
    val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }

    val resolveInfos = try {
        pm.queryIntentActivities(mainIntent, 0)
    } catch (e: Exception) {
        emptyList()
    }

    val appList = mutableListOf<InstalledAppItem>()
    val seenPackages = mutableSetOf<String>()

    for (ri in resolveInfos) {
        val packageName = ri.activityInfo.packageName
        if (packageName.isBlank() || seenPackages.contains(packageName)) continue
        seenPackages.add(packageName)

        val appName = try {
            ri.loadLabel(pm).toString()
        } catch (e: Exception) {
            packageName
        }

        val iconDrawable = try {
            ri.loadIcon(pm)
        } catch (e: Exception) {
            null
        }

        val isSystemApp = try {
            val appInfo = pm.getApplicationInfo(packageName, 0)
            (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        } catch (e: Exception) {
            false
        }

        val category = determineCategory(packageName, appName)

        appList.add(
            InstalledAppItem(
                packageName = packageName,
                appName = appName,
                iconDrawable = iconDrawable,
                category = category,
                isSystemApp = isSystemApp
            )
        )
    }

    // Sort: whitelisted apps first, then alphabetically by app name
    return appList.sortedWith(compareBy({ it.appName.lowercase() }))
}

private fun determineCategory(packageName: String, appName: String): String {
    val lowerPkg = packageName.lowercase()
    val lowerName = appName.lowercase()

    return when {
        lowerPkg.contains("game") || lowerName.contains("game") || lowerName.contains("craft") || lowerName.contains("puzzle") -> "Games"
        lowerPkg.contains("learn") || lowerPkg.contains("edu") || lowerPkg.contains("math") || lowerName.contains("learn") || lowerName.contains("calculator") -> "Education"
        lowerPkg.contains("youtube") || lowerPkg.contains("video") || lowerPkg.contains("media") || lowerPkg.contains("music") || lowerName.contains("kids") || lowerName.contains("player") -> "Media"
        lowerPkg.contains("camera") || lowerPkg.contains("clock") || lowerPkg.contains("settings") || lowerPkg.contains("contacts") || lowerPkg.contains("file") -> "Utility"
        else -> "Other"
    }
}

@Preview(showBackground = true)
@Composable
fun AppItemRowPreview() {
    KiddyTimeTheme {
        AppItemRow(
            app = InstalledAppItem(
                packageName = "com.google.android.youtube.kids",
                appName = "YouTube Kids",
                iconDrawable = null,
                category = "Media",
                isSystemApp = false
            ),
            isWhitelisted = true,
            onToggle = {}
        )
    }
}
