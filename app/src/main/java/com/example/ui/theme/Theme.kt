package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = PleiadesOrange,
    onPrimary = PleiadesBlack,
    primaryContainer = PleiadesOrangeSoft,
    onPrimaryContainer = PleiadesBlack,
    secondary = PleiadesGraphite,
    onSecondary = PleiadesWhite,
    secondaryContainer = PleiadesSurfaceAlt,
    onSecondaryContainer = PleiadesBlack,
    tertiary = PleiadesOrangeTextLight,
    onTertiary = PleiadesWhite,
    tertiaryContainer = PleiadesInfoSoft,
    onTertiaryContainer = PleiadesInfo,
    background = PleiadesOffWhite,
    onBackground = PleiadesBlack,
    surface = PleiadesWhite,
    onSurface = PleiadesBlack,
    surfaceVariant = PleiadesSurfaceAlt,
    onSurfaceVariant = PleiadesTextMutedLight,
    outline = PleiadesOutlineLight,
    outlineVariant = PleiadesSurfaceAlt,
    error = PleiadesError,
    onError = PleiadesWhite,
    errorContainer = PleiadesErrorSoft,
    onErrorContainer = PleiadesError
)

private val DarkColorScheme = darkColorScheme(
    primary = PleiadesOrange,
    onPrimary = PleiadesBlack,
    primaryContainer = PleiadesGraphite,
    onPrimaryContainer = PleiadesOrangeHover,
    secondary = PleiadesOrangeHover,
    onSecondary = PleiadesBlack,
    secondaryContainer = PleiadesGraphite,
    onSecondaryContainer = PleiadesWhite,
    tertiary = PleiadesOrange,
    onTertiary = PleiadesBlack,
    background = PleiadesBlack,
    onBackground = PleiadesWhite,
    surface = PleiadesGraphite,
    onSurface = PleiadesWhite,
    surfaceVariant = PleiadesGraphite,
    onSurfaceVariant = PleiadesTextMutedDark,
    outline = PleiadesOutlineDark,
    outlineVariant = PleiadesGraphite,
    error = PleiadesErrorSoft,
    onError = PleiadesBlack,
    errorContainer = PleiadesError,
    onErrorContainer = PleiadesWhite
)

val PleiadesShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PleiadesOrbitaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = PleiadesTypography,
        shapes = PleiadesShapes,
        content = content
    )
}
