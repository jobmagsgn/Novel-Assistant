package app.novelassistant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF2E3A59)
private val Paper = Color(0xFFFBF8F3)

private val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = Color.White,
    secondary = Color(0xFF8A6D3B),
    background = Paper,
    surface = Paper,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB8C4E6),
    onPrimary = Color(0xFF1A2238),
    secondary = Color(0xFFD9BF8C),
)

/** Light/dark for now; sepia and font settings arrive with the editor (Phase 2). */
@Composable
fun NovelTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
