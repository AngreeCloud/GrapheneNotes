package com.angreecloud.theclosedscroll.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.angreecloud.theclosedscroll.data.AppTheme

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

private val ParchmentColors = lightColorScheme(
    primary = Color(0xFF8A5A2B),
    onPrimary = Color.White,
    background = Color(0xFFF1E7D3),
    onBackground = Color(0xFF2A2118),
    surface = Color(0xFFFAF3E3),
    onSurface = Color(0xFF2A2118),
    surfaceVariant = Color(0xFFE8DCC6),
    onSurfaceVariant = Color(0xFF6B5E4C),
    outline = Color(0xFFD5C6AC),
    error = Color(0xFF8C1D18),
)

private val SlateColors = darkColorScheme(
    primary = Color(0xFF6FA8DC),
    onPrimary = Color(0xFF08111A),
    background = Color(0xFF0F141A),
    onBackground = Color(0xFFDCE3EA),
    surface = Color(0xFF161D25),
    onSurface = Color(0xFFDCE3EA),
    surfaceVariant = Color(0xFF1D2732),
    onSurfaceVariant = Color(0xFF8FA0B2),
    outline = Color(0xFF2A3644),
    error = Color(0xFFFFB4AB),
)

@Composable
fun TheClosedScrollTheme(
    theme: AppTheme = AppTheme.Dark,
    content: @Composable () -> Unit,
) {
    val colors = when (theme) {
        AppTheme.Dark -> DarkColors
        AppTheme.Light -> LightColors
        AppTheme.Parchment -> ParchmentColors
        AppTheme.Slate -> SlateColors
    }
    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content,
    )
}
