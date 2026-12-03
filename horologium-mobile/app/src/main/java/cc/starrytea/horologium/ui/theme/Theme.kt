package cc.starrytea.horologium.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

private val LocalMagnoliaColors = staticCompositionLocalOf { magnoliaColors(dark = false) }
private val LocalMagnoliaType = staticCompositionLocalOf { MagnoliaType() }

object Magnolia {
    val colors: MagnoliaColors
        @Composable @ReadOnlyComposable
        get() = LocalMagnoliaColors.current
    val type: MagnoliaType
        @Composable @ReadOnlyComposable
        get() = LocalMagnoliaType.current
}

@Composable
fun MagnoliaTheme(
    dark: Boolean = isSystemInDarkTheme(),
    accent: Color? = null,
    content: @Composable () -> Unit,
) {
    val colors =
        remember(dark, accent) {
            if (accent != null) magnoliaColors(dark, accent = accent) else magnoliaColors(dark)
        }
    val type = remember { MagnoliaType() }

    CompositionLocalProvider(
        LocalMagnoliaColors provides colors,
        LocalMagnoliaType provides type,
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme(colors, dark),
            typography = materialTypography(type),
            shapes = materialShapes(),
            content = content,
        )
    }
}

fun Modifier.floatShadow(
    colors: MagnoliaColors,
    shape: Shape = Radius.shapeLg,
) = shadow(
    elevation = 12.dp,
    shape = shape,
    ambientColor = colors.floatShadow,
    spotColor = colors.floatShadow,
)

@Composable
fun thinBorder() = BorderStroke(Borders.thin, Magnolia.colors.border)

private fun materialColorScheme(
    colors: MagnoliaColors,
    dark: Boolean,
): ColorScheme {
    val n = colors.neutrals
    return (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = colors.accent.full,
        onPrimary = if (dark) n.base else n.highlight,
        primaryContainer = colors.accent.t25,
        onPrimaryContainer = n.highlight,
        background = n.base,
        onBackground = n.text,
        surface = n.cream,
        onSurface = n.text,
        surfaceVariant = n.foam,
        onSurfaceVariant = n.subtext1,
        outline = n.tea,
        outlineVariant = n.tea,
        error = colors.error.full,
        errorContainer = colors.error.t25,
    )
}

private fun materialTypography(type: MagnoliaType) =
    Typography(
        displayLarge = type.display3xl,
        displayMedium = type.display2xl,
        headlineLarge = type.displayXl,
        headlineMedium = type.displayLg,
        titleLarge = type.displayLg,
        titleMedium = type.bodyStrong,
        bodyLarge = type.body,
        bodyMedium = type.small,
        bodySmall = type.caption,
        labelLarge = type.bodyStrong.copy(fontSize = TextSize.sm),
        labelMedium = type.caption,
        labelSmall = type.caption,
    )

private fun materialShapes() =
    Shapes(
        small = RoundedCornerShape(Radius.sm),
        medium = RoundedCornerShape(Radius.md),
        large = RoundedCornerShape(Radius.lg),
    )
