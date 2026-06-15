package com.example.studytaskmanager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Purple palette matching the app mockup
private val Purple = Color(0xFF5B2EC9)
private val PurpleLight = Color(0xFF7C5CDB)
private val PurpleContainerLight = Color(0xFFE9E2FA)

private val LightColors = lightColorScheme(
    primary = Purple,
    onPrimary = Color.White,
    primaryContainer = PurpleContainerLight,
    onPrimaryContainer = Color(0xFF2A1364),
    secondary = Color(0xFF625B71),
    background = Color(0xFFF7F6FB),
    surface = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = PurpleLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3F2A85),
    onPrimaryContainer = Color(0xFFE9E2FA),
    secondary = Color(0xFFCCC2DC),
    background = Color(0xFF12121F),
    surface = Color(0xFF1B1B2B),
)

/** App theme; darkTheme is driven by the DataStore preference, not the system. */
@Composable
fun StudyTaskManagerTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
