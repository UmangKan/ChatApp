// app/src/main/java/com/chatapp/ui/theme/Theme.kt
package com.chatapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.frontend.ui.theme.*

private val DarkColorScheme = darkColorScheme(
    primary = MessengerBlue,
    secondary = MessengerBlueLight,
    tertiary = White,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = WhiteText,
    onSecondary = BlackText,
    onTertiary = BlackText,
    onBackground = WhiteText,
    onSurface = WhiteText,
    surfaceVariant = DarkInput,
    outline = GrayText
)

private val LightColorScheme = lightColorScheme(
    primary = MessengerBlue,
    secondary = MessengerBlueLight,
    tertiary = White,
    background = White,
    surface = White,
    onPrimary = WhiteText,
    onSecondary = BlackText,
    onTertiary = BlackText,
    onBackground = BlackText,
    onSurface = BlackText,
    surfaceVariant = LightGray,
    outline = GrayText
)

@Composable
fun ChatAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}