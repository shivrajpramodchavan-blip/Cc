package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SafeCheckLightColorScheme = lightColorScheme(
    primary = SafeOrange,
    onPrimary = PureWhite,
    primaryContainer = GentlePeach,
    onPrimaryContainer = DeepOrange,
    secondary = BrightOrange,
    onSecondary = PureWhite,
    secondaryContainer = SoftCream,
    onSecondaryContainer = DarkSlate,
    tertiary = SignalYellow,
    onTertiary = PureWhite,
    background = WarmCream,
    onBackground = DarkSlate,
    surface = PureWhite,
    onSurface = DarkSlate,
    surfaceVariant = SoftCream,
    onSurfaceVariant = MutedSlate,
    outline = PeachBorder,
    outlineVariant = WarmDivider,
    error = SignalRed,
    onError = PureWhite,
    errorContainer = SignalRedBg,
    onErrorContainer = SignalRed
)

private val SafeCheckShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SafeCheckTheme(
    content: @Composable () -> Unit
) {
    // Strictly light, warm, trustworthy cream/peach/orange theme per design brief
    MaterialTheme(
        colorScheme = SafeCheckLightColorScheme,
        typography = SafeCheckTypography,
        shapes = SafeCheckShapes,
        content = content
    )
}
