package com.angreecloud.theclosedscroll.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Gold,
    onPrimary = OnGold,
    background = Ink,
    onBackground = Parchment,
    surface = SurfaceDark,
    onSurface = Parchment,
    surfaceVariant = CardDark,
    onSurfaceVariant = Muted,
    outline = BorderDark,
)

private val LightColors = lightColorScheme(
    primary = Wax,
    onPrimary = Color.White,
    background = Paper,
    onBackground = PaperText,
    surface = PaperSurface,
    onSurface = PaperText,
    surfaceVariant = Paper,
    onSurfaceVariant = PaperMuted,
    outline = PaperBorder,
)

@Composable
fun TheClosedScrollTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}
