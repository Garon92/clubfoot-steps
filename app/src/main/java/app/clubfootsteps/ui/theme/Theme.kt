package app.clubfootsteps.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import app.clubfootsteps.data.ColorPalette
import app.clubfootsteps.data.ThemeMode
import app.clubfootsteps.domain.BraceState

/** Colours for brace states, used consistently in the ring, timeline, chart and widget. */
@Immutable
data class StatusColors(
    val on: Color,
    val onContainer: Color,
    val onContent: Color,
    val off: Color,
    val offContainer: Color,
    val offContent: Color,
    val over: Color,
    val overContainer: Color,
    val overContent: Color,
    val paused: Color,
    val pausedContainer: Color,
    val track: Color,
) {
    fun of(state: BraceState): Color = when (state) {
        BraceState.ON -> on
        BraceState.OFF -> off
        BraceState.PAUSED -> paused
    }
}

private val BaseTypography = Typography()

val AppTypography = BaseTypography.copy(
    displayLarge = BaseTypography.displayLarge.copy(
        fontSize = 56.sp,
        lineHeight = 60.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-1).sp,
        fontFeatureSettings = "tnum",
    ),
    displaySmall = BaseTypography.displaySmall.copy(fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"),
    headlineMedium = BaseTypography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
    headlineSmall = BaseTypography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = BaseTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = BaseTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = BaseTypography.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
)

val LocalStatusColors = staticCompositionLocalOf { statusColorsOf(ColorPalette.FOREST, dark = false) }

/** Whether the app shows its dark colours, from the theme setting or the system. */
val LocalDarkTheme = staticCompositionLocalOf { false }

/** The palette in use, for the screens' background picture ([ThemedBackground]). */
val LocalPalette = staticCompositionLocalOf { ColorPalette.FOREST }

/**
 * The screen's background: the theme's wallpaper, drawn [scale] times its normal size (previews draw it
 * smaller). Content goes on top.
 */
@Composable
fun ThemedBackground(
    modifier: Modifier = Modifier,
    palette: ColorPalette = LocalPalette.current,
    scale: Float = 1f,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val dark = LocalDarkTheme.current
    Box(modifier) {
        // In a layer of its own, so a ticking countdown on top doesn't redraw the picture.
        Spacer(
            Modifier
                .matchParentSize()
                .graphicsLayer()
                .drawBehind { drawWallpaper(palette, dark, scale) },
        )
        content()
    }
}

@Composable
fun ClubfootTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    palette: ColorPalette = ColorPalette.FOREST,
    /** Ordinary controls in the theme's colours over its wallpaper (see AppSettings.plainControls). */
    plain: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark && !palette.darkWallpaper
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    val colorScheme = remember(palette, dark) { colorSchemeOf(palette, dark) }
    val statusColors = remember(palette, dark) { statusColorsOf(palette, dark) }
    val look = lookOf(palette, plain)
    val typography = remember(look) { typographyOf(look, AppTypography) }
    val shapes = remember(look) { materialShapesOf(look.corners) }
    CompositionLocalProvider(
        LocalStatusColors provides statusColors,
        LocalDarkTheme provides dark,
        LocalPalette provides palette,
        LocalLook provides look,
        LocalSkin provides skinOf(palette, plain),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}
