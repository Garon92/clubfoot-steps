package app.clubfootsteps.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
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

private val LightStatus = StatusColors(
    on = Color(0xFF3D7A5A),
    onContainer = Color(0xFFDDEFE4),
    onContent = Color(0xFF123524),
    off = Color(0xFFD08A3E),
    offContainer = Color(0xFFFBE7D3),
    offContent = Color(0xFF5A3208),
    over = Color(0xFFC24A3A),
    overContainer = Color(0xFFF9DCD6),
    overContent = Color(0xFF5C150C),
    paused = Color(0xFFCFC6BE),
    pausedContainer = Color(0xFFF1EAE2),
    track = Color(0xFFECE4DB),
)

private val DarkStatus = StatusColors(
    on = Color(0xFF8FD1AA),
    onContainer = Color(0xFF1F3A2B),
    onContent = Color(0xFFC6F0D6),
    off = Color(0xFFF2B67C),
    offContainer = Color(0xFF45301B),
    offContent = Color(0xFFFFDDBF),
    over = Color(0xFFF2A193),
    overContainer = Color(0xFF4A231D),
    overContent = Color(0xFFFFDAD3),
    paused = Color(0xFF5E5650),
    pausedContainer = Color(0xFF2C2723),
    track = Color(0xFF2E2925),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF3D7A5A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EBDD),
    onPrimaryContainer = Color(0xFF0F2E1D),
    secondary = Color(0xFF9A5B22),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBE3CC),
    onSecondaryContainer = Color(0xFF3A1E05),
    tertiary = Color(0xFF8A5A73),
    onTertiary = Color.White,
    background = Color(0xFFFAF6F1),
    onBackground = Color(0xFF2A2420),
    surface = Color(0xFFFAF6F1),
    onSurface = Color(0xFF2A2420),
    surfaceVariant = Color(0xFFEFE7DF),
    onSurfaceVariant = Color(0xFF665C55),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F0E9),
    surfaceContainer = Color(0xFFF2EBE3),
    surfaceContainerHigh = Color(0xFFECE4DB),
    surfaceContainerHighest = Color(0xFFE6DDD3),
    outline = Color(0xFF9C918A),
    outlineVariant = Color(0xFFDDD3CA),
    tertiaryContainer = Color(0xFFF6DDEA),
    onTertiaryContainer = Color(0xFF3A1A2C),
    inverseSurface = Color(0xFF352F2B),
    inverseOnSurface = Color(0xFFF7EFE8),
    inversePrimary = Color(0xFF8FD1AA),
    surfaceTint = Color(0xFF3D7A5A),
    surfaceBright = Color(0xFFFFFBF7),
    surfaceDim = Color(0xFFE2D9CF),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    scrim = Color.Black,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FD1AA),
    onPrimary = Color(0xFF003920),
    primaryContainer = Color(0xFF1F5238),
    onPrimaryContainer = Color(0xFFABEEC5),
    secondary = Color(0xFFF2B67C),
    onSecondary = Color(0xFF4A2706),
    secondaryContainer = Color(0xFF6B3F14),
    onSecondaryContainer = Color(0xFFFFDCBE),
    tertiary = Color(0xFFE2B6CC),
    onTertiary = Color(0xFF432A39),
    background = Color(0xFF15120F),
    onBackground = Color(0xFFECE5DE),
    surface = Color(0xFF15120F),
    onSurface = Color(0xFFECE5DE),
    surfaceVariant = Color(0xFF3A3430),
    onSurfaceVariant = Color(0xFFCFC5BD),
    surfaceContainerLowest = Color(0xFF100D0B),
    surfaceContainerLow = Color(0xFF1D1916),
    surfaceContainer = Color(0xFF221E1A),
    surfaceContainerHigh = Color(0xFF2C2723),
    surfaceContainerHighest = Color(0xFF37312C),
    outline = Color(0xFF998F88),
    outlineVariant = Color(0xFF4C4540),
    tertiaryContainer = Color(0xFF5B3F4F),
    onTertiaryContainer = Color(0xFFFFD8E8),
    inverseSurface = Color(0xFFECE5DE),
    inverseOnSurface = Color(0xFF2A2420),
    inversePrimary = Color(0xFF3D7A5A),
    surfaceTint = Color(0xFF8FD1AA),
    surfaceBright = Color(0xFF3B3531),
    surfaceDim = Color(0xFF15120F),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    scrim = Color.Black,
)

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

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
)

val LocalStatusColors = staticCompositionLocalOf { LightStatus }

@Composable
fun ClubfootTheme(themeMode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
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
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    CompositionLocalProvider(LocalStatusColors provides if (dark) DarkStatus else LightStatus) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
