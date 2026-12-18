package com.urekadev.kiddytime.ui.dashboard

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.provider.Settings
import android.widget.Toast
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import com.urekadev.kiddytime.ui.components.PinDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.urekadev.kiddytime.data.repository.KiddyRepository
import com.urekadev.kiddytime.data.repository.ParentPinManager
import com.urekadev.kiddytime.receiver.KidsDeviceAdminReceiver
import com.urekadev.kiddytime.service.KidsControlAccessibilityService
import com.urekadev.kiddytime.service.KidsLocalVpnService
import com.urekadev.kiddytime.ui.components.DashboardIconBadge
import com.urekadev.kiddytime.ui.theme.AccentIndigo
import com.urekadev.kiddytime.ui.theme.KiddyTimeTheme

@Composable
fun SecuritySettingsScreen(
    repository: KiddyRepository = KiddyRepository.getInstance(LocalContext.current),
    pinManager: ParentPinManager = ParentPinManager.getInstance(LocalContext.current)
) {
    val context = LocalContext.current
    val isParentalControlActive by repository.isParentalControlActive.collectAsState()
    val isVpnEnabled by repository.isVpnEnabled.collectAsState()

    var showChangePinDialog by remember { mutableStateOf(false) }
    var showExitAuthDialog by remember { mutableStateOf(false) }

    val isDeviceAdminActive = remember(context) {
        checkIsDeviceAdminActive(context)
    }

    val isAccessibilityEnabled = remember(context) {
        checkIsAccessibilityServiceEnabled(context)
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 340.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Illustrated Header Card (Full Line Span)
        item(span = { GridItemSpan(maxLineSpan) }) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DashboardIconBadge(
                        icon = Icons.Rounded.Shield,
                        containerColor = AccentIndigo,
                        contentColor = Color.White
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Security & Protections",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Manage system protections, PIN & permissions",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Change PIN Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = "PIN",
                            tint = AccentIndigo,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Parent PIN Code",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Current PIN: ${"•".repeat(pinManager.getPin().length)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = { showChangePinDialog = true },
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo)
                    ) {
                        Text("Change PIN", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Background Protection Toggle Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Parental Protection",
                            tint = if (isParentalControlActive) AccentIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Background Parental Control",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isParentalControlActive) "Active app enforcement enabled" else "Control enforcement paused",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Switch(
                        checked = isParentalControlActive,
                        onCheckedChange = { enabled ->
                            repository.setParentalControlActive(enabled)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AccentIndigo
                        )
                    )
                }
            }
        }

        // Section Title: System Permission Triggers (Full Line Span)
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = "System Protection Status & Triggers",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // 1. Device Admin Status
        item {
            SecurityPermissionCard(
                title = "Device Administrator Protection",
                description = "Prevents children from unauthorized app uninstallation",
                icon = Icons.Rounded.AdminPanelSettings,
                isActive = isDeviceAdminActive,
                buttonText = "Device Admin",
                onAction = {
                    openDeviceAdminSettings(context)
                }
            )
        }

        // 2. Accessibility Service Status
        item {
            SecurityPermissionCard(
                title = "Accessibility Monitoring Service",
                description = "Required to detect app launches and enforce time limits",
                icon = Icons.Rounded.AccessibilityNew,
                isActive = isAccessibilityEnabled,
                buttonText = "Accessibility",
                onAction = {
                    openAccessibilitySettings(context)
                }
            )
        }

        // 3. Local VPN Filter Status
        item {
            SecurityPermissionCard(
                title = "Local Content Filter VPN",
                description = "Enforces local network boundaries and web filtering",
                icon = Icons.Rounded.VpnLock,
                isActive = isVpnEnabled,
                buttonText = if (isVpnEnabled) "Stop VPN" else "Start VPN",
                onAction = {
                    if (isVpnEnabled) {
                        KidsLocalVpnService.stop(context)
                    } else {
                        val vpnIntent = VpnService.prepare(context)
                        if (vpnIntent != null) {
                            try {
                                context.startActivity(vpnIntent)
                            } catch (e: Exception) {
                                openVpnSettings(context)
                            }
                        } else {
                            KidsLocalVpnService.start(context)
                        }
                    }
                }
            )
        }

        // 4. Exit Kids Mode (Parent Authorization)
        item {
            SecurityPermissionCard(
                title = "Exit Kids Mode",
                description = "Exit launcher and return to system home (requires parent PIN)",
                icon = Icons.AutoMirrored.Rounded.ExitToApp,
                isActive = false,
                buttonText = "Exit Kids Mode",
                onAction = {
                    showExitAuthDialog = true
                }
            )
        }
    }

    if (showExitAuthDialog) {
        PinDialog(
            onPinVerified = {
                showExitAuthDialog = false
                try {
                    val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_HOME)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(homeIntent)
                } catch (e: Exception) {
                    Toast.makeText(context, "Unable to exit launcher", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { showExitAuthDialog = false },
            title = "Parent Authorization",
            subtitle = "Enter PIN to exit Kids Mode"
        )
    }

    // Change PIN Dialog
    if (showChangePinDialog) {
        ChangePinDialog(
            pinManager = pinManager,
            onDismiss = { showChangePinDialog = false },
            onPinChanged = {
                Toast.makeText(context, "PIN successfully updated!", Toast.LENGTH_SHORT).show()
                showChangePinDialog = false
            }
        )
    }
}

@Composable
fun SecurityPermissionCard(
    title: String,
    description: String,
    icon: ImageVector,
    isActive: Boolean,
    buttonText: String,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isActive) AccentIndigo else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(28.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isActive) AccentIndigo.copy(alpha = 0.15f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = if (isActive) AccentIndigo else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isActive) "Active & Protected" else "Action Required",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) AccentIndigo else MaterialTheme.colorScheme.error
                        )
                    }
                }

                OutlinedButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(buttonText, color = AccentIndigo, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open Settings",
                        modifier = Modifier.size(16.dp),
                        tint = AccentIndigo
                    )
                }
            }
        }
    }
}

@Composable
fun ChangePinDialog(
    pinManager: ParentPinManager,
    onDismiss: () -> Unit,
    onPinChanged: () -> Unit
) {
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text("Change Parent PIN", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = oldPin,
                    onValueChange = { oldPin = it },
                    label = { Text("Current PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it },
                    label = { Text("New 4-digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { confirmPin = it },
                    label = { Text("Confirm New PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!pinManager.validatePin(oldPin)) {
                        errorMessage = "Incorrect current PIN"
                    } else if (newPin.length < 4) {
                        errorMessage = "New PIN must be at least 4 digits"
                    } else if (newPin != confirmPin) {
                        errorMessage = "New PINs do not match"
                    } else {
                        if (pinManager.setPin(newPin)) {
                            onPinChanged()
                        } else {
                            errorMessage = "Failed to update PIN"
                        }
                    }
                },
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo)
            ) {
                Text("Save PIN", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun checkIsDeviceAdminActive(context: Context): Boolean {
    val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager ?: return false
    val componentName = ComponentName(context, KidsDeviceAdminReceiver::class.java)
    return dpm.isAdminActive(componentName)
}

private fun checkIsAccessibilityServiceEnabled(context: Context): Boolean {
    val expectedComponentName = ComponentName(context, KidsControlAccessibilityService::class.java)
    val enabledServicesSetting = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false

    val colonSplit = enabledServicesSetting.split(":")
    return colonSplit.any { componentString ->
        val enabledComponent = ComponentName.unflattenFromString(componentString)
        enabledComponent == expectedComponentName
    }
}

private fun openDeviceAdminSettings(context: Context) {
    try {
        val componentName = ComponentName(context, KidsDeviceAdminReceiver::class.java)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, componentName)
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Activate Kiddy Time Protection")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        try {
            val intent = Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e2: Exception) {
            Toast.makeText(context, "Cannot open Security Settings", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun openAccessibilitySettings(context: Context) {
    try {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Cannot open Accessibility Settings", Toast.LENGTH_SHORT).show()
    }
}

private fun openVpnSettings(context: Context) {
    try {
        val intent = Intent(Settings.ACTION_VPN_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Cannot open VPN Settings", Toast.LENGTH_SHORT).show()
    }
}

@Preview(showBackground = true)
@Composable
fun SecurityCardPreview() {
    KiddyTimeTheme {
        SecurityPermissionCard(
            title = "Device Administrator Protection",
            description = "Prevents unauthorized app uninstallation",
            icon = Icons.Rounded.AdminPanelSettings,
            isActive = true,
            buttonText = "Device Admin Settings",
            onAction = {}
        )
    }
}
