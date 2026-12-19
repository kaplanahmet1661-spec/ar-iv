package com.kurumsal.arsiv.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Navy = Color(0xFF0B2A4A)
val Gold = Color(0xFFC9A227)
val Surface0 = Color(0xFFF4F6F9)

private val scheme = lightColorScheme(
    primary = Navy, onPrimary = Color.White,
    secondary = Gold, onSecondary = Color.White,
    primaryContainer = Color(0xFFDCE6F2), onPrimaryContainer = Navy,
    background = Surface0, surface = Color.White,
    surfaceVariant = Color(0xFFE9EEF4), error = Color(0xFFB3261E)
)

private val type = Typography(
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun ArsivTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = scheme, typography = type, content = content)
