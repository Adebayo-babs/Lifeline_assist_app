package com.example.lifeline_assist_app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

//  Brand Colors

val LifelineRed       = Color(0xFFD32F2F)   // Primary — SOS urgency
val LifelineRedLight  = Color(0xFFFF6659)
val LifelineRedDark   = Color(0xFF9A0007)

val LifelineTeal      = Color(0xFF00897B)   // Secondary — calm / medical
val LifelineTealLight = Color(0xFF4EBAAA)
val LifelineTealDark  = Color(0xFF005B4F)

val LifelineSurface   = Color(0xFFF5F5F5)
val LifelineOnSurface = Color(0xFF1A1A1A)

val DarkBackground    = Color(0xFF121212)
val DarkSurface       = Color(0xFF1E1E1E)

// Light Color Scheme

private val LightColorScheme = lightColorScheme(
    primary          = LifelineRed,
    onPrimary        = Color.White,
    primaryContainer = Color(0xFFFFDAD6),
    secondary        = LifelineTeal,
    onSecondary      = Color.White,
    background       = LifelineSurface,
    onBackground     = LifelineOnSurface,
    surface          = Color.White,
    onSurface        = LifelineOnSurface,
    error            = Color(0xFFB00020)
)

// Dark Color Scheme
private val DarkColorScheme = darkColorScheme(
    primary          = LifelineRedLight,
    onPrimary        = Color.Black,
    primaryContainer = LifelineRedDark,
    secondary        = LifelineTealLight,
    onSecondary      = Color.Black,
    background       = DarkBackground,
    onBackground     = Color.White,
    surface          = DarkSurface,
    onSurface        = Color.White,
    error            = Color(0xFFCF6679)
)

@Composable
fun Lifeline_Assist_AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}