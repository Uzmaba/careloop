package com.uzmaba.careloop1.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// DeepGreen is the primary colour because white text on it is easier to read than on Sage.
private val CareloopColors = lightColorScheme(
    primary = DeepGreen,
    onPrimary = SurfaceWhite,
    primaryContainer = SoftSage,
    onPrimaryContainer = MainText,
    secondary = DeepGreen,
    onSecondary = SurfaceWhite,
    secondaryContainer = SoftSage,
    onSecondaryContainer = MainText,
    background = Cream,
    onBackground = MainText,
    surface = SurfaceWhite,
    onSurface = MainText,
    surfaceVariant = SurfaceWhite,
    onSurfaceVariant = SecondaryText,
    outline = Sage,
    error = ErrorRed
)

// Light theme only for now, so the documented palette is the same on every device.
@Composable
fun CARELOOP1Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CareloopColors,
        typography = Typography,
        content = content
    )
}
