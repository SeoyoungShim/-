package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF252340)

private val ForestOfHopeColorScheme = darkColorScheme(
    primary = StarlightGold,
    onPrimary = MidnightNavy,
    primaryContainer = TwilightPurple,
    onPrimaryContainer = LetterCream,
    secondary = DreamLavender,
    onSecondary = MidnightNavy,
    secondaryContainer = ForestGreen,
    onSecondaryContainer = LetterCream,
    tertiary = MoonlightBlue,
    onTertiary = MidnightNavy,
    background = MidnightNavy,
    onBackground = LetterCream,
    surface = TwilightPurpleDark,
    onSurface = LetterCream,
    surfaceVariant = ColorSurfaceVariant,
    onSurfaceVariant = SoftLavenderMist,
    outline = DreamLavender.copy(alpha = 0.45f),
    outlineVariant = TwilightPurple,
    error = MailboxRed,
    onError = LetterCream,
)

val ForestShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun ForestOfHopeTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ForestOfHopeColorScheme,
        typography = Typography,
        shapes = ForestShapes,
        content = content,
    )
}
