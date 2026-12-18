package com.urekadev.kiddytime.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.urekadev.kiddytime.data.repository.ParentPinManager
import com.urekadev.kiddytime.ui.theme.AccentCoral
import com.urekadev.kiddytime.ui.theme.AccentMint
import com.urekadev.kiddytime.ui.theme.AccentSkyBlue
import com.urekadev.kiddytime.ui.theme.KiddyTimeTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun PinDialog(
    onPinVerified: () -> Unit,
    onDismiss: () -> Unit,
    title: String = "Parent Authorization",
    subtitle: String = "Enter 4-digit parent PIN to continue",
    pinManager: ParentPinManager = ParentPinManager.getInstance(LocalContext.current)
) {
    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val isDark = isSystemInDarkTheme()

    val dialogGradient = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1E293B),
                Color(0xFF0F172A),
                Color(0xFF1E1B4B)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFF3E0),
                Color(0xFFE0F7FA),
                Color(0xFFF3E5F5)
            )
        )
    }

    fun onKeyPress(char: Char) {
        if (enteredPin.length < 4 && !isError) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val updated = enteredPin + char
            enteredPin = updated

            if (updated.length == 4) {
                if (pinManager.validatePin(updated)) {
                    isError = false
                    errorMessage = null
                    onPinVerified()
                } else {
                    isError = true
                    errorMessage = "Incorrect PIN"
                    scope.launch {
                        shakeOffset.animateTo(
                            targetValue = 12f,
                            animationSpec = spring(dampingRatio = 0.2f, stiffness = 400f)
                        )
                        shakeOffset.animateTo(0f, animationSpec = tween(500))
                        delay(600)
                        enteredPin = ""
                        isError = false
                        errorMessage = null
                    }
                }
            }
        }
    }

    fun onDeletePress() {
        if (enteredPin.isNotEmpty() && !isError) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            enteredPin = enteredPin.dropLast(1)
            errorMessage = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints {
            val isLandscape = maxHeight < 500.dp || maxWidth > maxHeight
            val buttonSize = if (isLandscape) 52.dp else 68.dp

            Card(
                modifier = Modifier
                    .fillMaxWidth(if (isLandscape) 0.94f else 0.88f)
                    .padding(16.dp)
                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(dialogGradient)
                        .padding(if (isLandscape) 16.dp else 24.dp)
                ) {
                    if (isLandscape) {
                        // Landscape Side-by-Side Layout
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            // Left Column: Header & Dots
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    IconButton(
                                        onClick = onDismiss,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Close",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                val badgeGradient = if (isError) {
                                    Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFDC2626)))
                                } else {
                                    Brush.linearGradient(listOf(AccentCoral, AccentSkyBlue))
                                }

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isDark) Color(0xFF334155).copy(alpha = 0.6f)
                                            else Color.White.copy(alpha = 0.6f)
                                        )
                                        .padding(4.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(badgeGradient)
                                    ) {
                                        Icon(
                                            imageVector = if (isError) Icons.Rounded.Lock else Icons.Rounded.Shield,
                                            contentDescription = "Security Badge",
                                            tint = Color.White,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Dots
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(4) { index ->
                                        val isFilled = index < enteredPin.length
                                        val dotScale by animateFloatAsState(
                                            targetValue = if (isFilled) 1.2f else 1.0f,
                                            label = "dotScale"
                                        )

                                        val dotColor = when {
                                            isError -> MaterialTheme.colorScheme.error
                                            isFilled -> AccentCoral
                                            else -> if (isDark) Color(0xFF475569) else Color(0xFFCBD5E1)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .scale(dotScale)
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isFilled) dotColor
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                                .border(
                                                    width = if (isFilled) 2.dp else 1.dp,
                                                    color = dotColor,
                                                    shape = CircleShape
                                                )
                                        )
                                    }
                                }

                                if (errorMessage != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = errorMessage!!,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            // Right Column: Keypad
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val digits = listOf(
                                    listOf('1', '2', '3'),
                                    listOf('4', '5', '6'),
                                    listOf('7', '8', '9')
                                )
                                digits.forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        row.forEach { digit ->
                                            KeypadButton(
                                                label = digit.toString(),
                                                buttonSize = buttonSize,
                                                onClick = { onKeyPress(digit) }
                                            )
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KeypadIconButton(
                                        icon = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "Delete",
                                        containerColor = AccentCoral.copy(alpha = 0.2f),
                                        iconColor = AccentCoral,
                                        buttonSize = buttonSize,
                                        onClick = { onDeletePress() }
                                    )
                                    KeypadButton(
                                        label = "0",
                                        buttonSize = buttonSize,
                                        onClick = { onKeyPress('0') }
                                    )
                                    KeypadIconButton(
                                        icon = Icons.Rounded.Check,
                                        contentDescription = "Confirm",
                                        containerColor = AccentMint.copy(alpha = 0.25f),
                                        iconColor = AccentMint,
                                        buttonSize = buttonSize,
                                        onClick = {
                                            if (enteredPin.length == 4) {
                                                if (pinManager.validatePin(enteredPin)) {
                                                    onPinVerified()
                                                } else {
                                                    isError = true
                                                    errorMessage = "Incorrect PIN"
                                                    scope.launch {
                                                        shakeOffset.animateTo(
                                                            12f,
                                                            spring(dampingRatio = 0.2f, stiffness = 400f)
                                                        )
                                                        shakeOffset.animateTo(0f, tween(500))
                                                        enteredPin = ""
                                                        isError = false
                                                    }
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        // Portrait Vertical Layout
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            val badgeGradient = if (isError) {
                                Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFDC2626)))
                            } else {
                                Brush.linearGradient(listOf(AccentCoral, AccentSkyBlue))
                            }

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isDark) Color(0xFF334155).copy(alpha = 0.6f)
                                        else Color.White.copy(alpha = 0.6f)
                                    )
                                    .padding(6.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(badgeGradient)
                                ) {
                                    Icon(
                                        imageVector = if (isError) Icons.Rounded.Lock else Icons.Rounded.Shield,
                                        contentDescription = "Security Badge",
                                        tint = Color.White,
                                        modifier = Modifier.size(48.dp)
                                    )

                                    if (!isError) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = Color.Yellow,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .align(Alignment.TopEnd)
                                                .offset(x = (-12).dp, y = 12.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(4) { index ->
                                    val isFilled = index < enteredPin.length
                                    val dotScale by animateFloatAsState(
                                        targetValue = if (isFilled) 1.25f else 1.0f,
                                        animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f),
                                        label = "dotScale"
                                    )

                                    val dotColor = when {
                                        isError -> MaterialTheme.colorScheme.error
                                        isFilled -> AccentCoral
                                        else -> if (isDark) Color(0xFF475569) else Color(0xFFCBD5E1)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .scale(dotScale)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isFilled) dotColor
                                                else MaterialTheme.colorScheme.surfaceVariant
                                            )
                                            .border(
                                                width = if (isFilled) 2.dp else 1.dp,
                                                color = dotColor,
                                                shape = CircleShape
                                            )
                                    )
                                }
                            }

                            if (errorMessage != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = errorMessage!!,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Column(
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val digits = listOf(
                                    listOf('1', '2', '3'),
                                    listOf('4', '5', '6'),
                                    listOf('7', '8', '9')
                                )
                                digits.forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        row.forEach { digit ->
                                            KeypadButton(
                                                label = digit.toString(),
                                                buttonSize = buttonSize,
                                                onClick = { onKeyPress(digit) }
                                            )
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    KeypadIconButton(
                                        icon = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "Delete",
                                        containerColor = AccentCoral.copy(alpha = 0.2f),
                                        iconColor = AccentCoral,
                                        buttonSize = buttonSize,
                                        onClick = { onDeletePress() }
                                    )
                                    KeypadButton(
                                        label = "0",
                                        buttonSize = buttonSize,
                                        onClick = { onKeyPress('0') }
                                    )
                                    KeypadIconButton(
                                        icon = Icons.Rounded.Check,
                                        contentDescription = "Confirm",
                                        containerColor = AccentMint.copy(alpha = 0.25f),
                                        iconColor = AccentMint,
                                        buttonSize = buttonSize,
                                        onClick = {
                                            if (enteredPin.length == 4) {
                                                if (pinManager.validatePin(enteredPin)) {
                                                    onPinVerified()
                                                } else {
                                                    isError = true
                                                    errorMessage = "Incorrect PIN"
                                                    scope.launch {
                                                        shakeOffset.animateTo(
                                                            12f,
                                                            spring(dampingRatio = 0.2f, stiffness = 400f)
                                                        )
                                                        shakeOffset.animateTo(0f, tween(500))
                                                        enteredPin = ""
                                                        isError = false
                                                    }
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KeypadButton(
    label: String,
    buttonSize: Dp = 68.dp,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1.0f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 500f),
        label = "btnScale"
    )

    val isDark = isSystemInDarkTheme()
    val buttonBg = if (isDark) Color(0xFF334155) else Color.White
    val textColor = MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = Modifier
            .size(buttonSize)
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = CircleShape,
        color = buttonBg,
        shadowElevation = if (isPressed) 1.dp else 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (buttonSize < 60.dp) 20.sp else 24.sp
                ),
                color = textColor
            )
        }
    }
}

@Composable
fun KeypadIconButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    iconColor: Color,
    buttonSize: Dp = 68.dp,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1.0f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 500f),
        label = "iconBtnScale"
    )

    Surface(
        modifier = Modifier
            .size(buttonSize)
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = CircleShape,
        color = containerColor,
        shadowElevation = if (isPressed) 1.dp else 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconColor,
                modifier = Modifier.size(if (buttonSize < 60.dp) 22.dp else 28.dp)
            )
        }
    }
}

@Preview(name = "Pin Dialog Light", showBackground = true)
@Composable
fun PinDialogLightPreview() {
    KiddyTimeTheme(darkTheme = false) {
        PinDialog(onPinVerified = {}, onDismiss = {})
    }
}

@Preview(name = "Pin Dialog Dark", showBackground = true)
@Composable
fun PinDialogDarkPreview() {
    KiddyTimeTheme(darkTheme = true) {
        PinDialog(onPinVerified = {}, onDismiss = {})
    }
}
