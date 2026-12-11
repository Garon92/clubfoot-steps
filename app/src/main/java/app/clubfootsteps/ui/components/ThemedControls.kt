package app.clubfootsteps.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import app.clubfootsteps.ui.theme.ButtonGeometry
import app.clubfootsteps.ui.theme.ButtonInk
import app.clubfootsteps.ui.theme.ButtonOutline
import app.clubfootsteps.ui.theme.ButtonShape
import app.clubfootsteps.ui.theme.FramePart
import app.clubfootsteps.ui.theme.LedgePart
import app.clubfootsteps.ui.theme.LocalDarkTheme
import app.clubfootsteps.ui.theme.LocalLook
import app.clubfootsteps.ui.theme.LocalPalette
import app.clubfootsteps.ui.theme.LocalSkin
import app.clubfootsteps.ui.theme.LocalStatusColors
import app.clubfootsteps.ui.theme.RingGeometry
import app.clubfootsteps.ui.theme.SlotPart
import app.clubfootsteps.ui.theme.drawButton
import app.clubfootsteps.ui.theme.drawRing
import app.clubfootsteps.ui.theme.frameInside
import app.clubfootsteps.ui.theme.frameOutside
import kotlin.math.roundToInt

/*
 * Buttons, the day's ring, dialogs and dots dressed in the theme (see Skin): a button like a soap bubble or a
 * wrapped mint, with a teddy's ears or a crown; the ring as a chain of bubbles or a vine with a bee at its tip.
 */

/** What a [ThemedButton] is for, and so its colours. */
enum class ButtonKind {
    /** The main thing to do. */
    PRIMARY,

    /** Taking the braces off. */
    OFF,

    /** A choice not made, a second thing to do. */
    SOFT,

    /** A small thing on the side: "Forgot to switch?", back. */
    ACCENT,
}

@Composable
private fun ButtonKind.colors(): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    val status = LocalStatusColors.current
    return when (this) {
        ButtonKind.PRIMARY -> scheme.primary to scheme.onPrimary
        ButtonKind.OFF -> status.offContainer to status.offContent
        ButtonKind.SOFT -> scheme.primaryContainer to scheme.onPrimaryContainer
        ButtonKind.ACCENT -> scheme.secondaryContainer to scheme.onSecondaryContainer
    }
}

/**
 * A button in the theme's skin: its outline, pattern and edge, and with [decor] what sticks out of it or
 * floats around it (ears, a crown, bubbles) and the stickers at its ends. Text on it reads at least as well
 * as on its plain colour. [height] includes the darker ledge under it; things sticking out of it need room
 * around it.
 */
@Composable
fun ThemedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.PRIMARY,
    height: Dp = 64.dp,
    decor: Boolean = true,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val skin = LocalSkin.current.button
    val dark = LocalDarkTheme.current
    val (base, label) = kind.colors()
    val glassy = skin.outline == ButtonOutline.BUBBLES
    val ink = remember(base, label, dark, glassy) { ButtonInk(base, label, dark, glassy) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 1f else 0f, label = "press")
    var textSize by remember { mutableStateOf(IntSize.Zero) }
    val shape = remember(skin, decor) { ButtonShape(skin, decor) }
    val ledge = if (skin.depth) height * LedgePart else 0.dp
    // Room at the ends for the stickers, or for the rounded ends.
    val side = if (decor && skin.ends != null) (height - ledge) * SlotPart + 6.dp else height * 0.34f
    Box(
        modifier
            .minimumInteractiveComponentSize()
            .height(height)
            .graphicsLayer {
                val scale = 1f - 0.03f * press
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.4f
            }
            .drawWithCache {
                val g = ButtonGeometry(skin, decor, size)
                onDrawBehind {
                    // Where the text is: centred on the button's body.
                    val clear = if (textSize == IntSize.Zero) {
                        Rect.Zero
                    } else {
                        Rect(g.body.center - Offset(textSize.width / 2f, textSize.height / 2f), Size(textSize.width.toFloat(), textSize.height.toFloat()))
                    }
                    drawButton(g, ink, clear, press)
                }
            }
            .clip(shape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = label),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(bottom = ledge),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides label, LocalTextStyle provides MaterialTheme.typography.labelLarge) {
            Row(
                Modifier
                    .offset { IntOffset(0, (ledge.toPx() * press).roundToInt()) }
                    .padding(horizontal = side)
                    .onSizeChanged { textSize = it },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

/**
 * The day's ring in the theme's skin, [progress] of it done in [color] and the rest in [trackColor], on a
 * plate of [plateColor]: along a circle, a wave or a hexagon; a band, a chain of bubbles, footprints, a vine;
 * with a boat, a bee or a bear at the tip of the part done.
 */
@Composable
fun ProgressRing(
    progress: Float,
    color: Color,
    trackColor: Color,
    plateColor: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val skin = LocalSkin.current.ring
    val dark = LocalDarkTheme.current
    // In thousandths: the ring is drawn again about once a minute as the day goes on, not every second.
    val stepped = (progress.coerceIn(0f, 1f) * 1000).roundToInt() / 1000f
    val animated by animateFloatAsState(stepped, label = "ring")
    Box(modifier, contentAlignment = Alignment.Center) {
        // The ring and what is in it each in a layer of their own: the countdown ticking doesn't draw the ring again.
        Spacer(
            Modifier
                .matchParentSize()
                .graphicsLayer()
                .drawWithCache {
                    val g = RingGeometry(skin, size, strokeWidth.toPx())
                    onDrawBehind { drawRing(g, animated, color, trackColor, plateColor, dark) }
                },
        )
        Box(Modifier.graphicsLayer(), contentAlignment = Alignment.Center, content = content)
    }
}

/**
 * An alert dialog cut to the theme's shape and edged its way, its title, text and buttons laid out as
 * Material's.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemedDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    val skin = LocalSkin.current
    val look = LocalLook.current
    val shape = look.corners.card
    val ink = frameInk()
    val typography = MaterialTheme.typography
    val pattern = cardPatternColor(LocalPalette.current, ink.dark)
    BasicAlertDialog(onDismissRequest = onDismissRequest, modifier = modifier) {
        Surface(
            modifier = Modifier.frameOutside(skin, FramePart.DIALOG, shape, ink),
            shape = shape,
            color = AlertDialogDefaults.containerColor,
            tonalElevation = AlertDialogDefaults.TonalElevation,
        ) {
            Column(
                Modifier
                    .frameInside(skin, FramePart.DIALOG, shape, ink, skin.card, pattern)
                    .padding(24.dp),
            ) {
                if (icon != null) {
                    // On the theme's badge: a heart, a flower, a bear's head.
                    val scheme = MaterialTheme.colorScheme
                    Box(
                        Modifier
                            .padding(bottom = 16.dp)
                            .size(52.dp)
                            .background(scheme.secondaryContainer, look.badge)
                            .align(Alignment.CenterHorizontally),
                        contentAlignment = Alignment.Center,
                    ) {
                        CompositionLocalProvider(LocalContentColor provides scheme.onSecondaryContainer) {
                            Box(Modifier.offset(y = 52.dp * look.badgeDrop)) { icon() }
                        }
                    }
                }
                if (title != null) {
                    CompositionLocalProvider(
                        LocalContentColor provides AlertDialogDefaults.titleContentColor,
                        LocalTextStyle provides typography.headlineSmall,
                    ) {
                        Box(
                            Modifier
                                .padding(bottom = 16.dp)
                                .align(if (icon == null) Alignment.Start else Alignment.CenterHorizontally),
                        ) { title() }
                    }
                }
                if (text != null) {
                    CompositionLocalProvider(
                        LocalContentColor provides AlertDialogDefaults.textContentColor,
                        LocalTextStyle provides typography.bodyMedium,
                    ) {
                        Box(
                            Modifier
                                .weight(1f, fill = false)
                                .padding(bottom = 24.dp),
                        ) { text() }
                    }
                }
                CompositionLocalProvider(LocalTextStyle provides typography.labelLarge) {
                    FlowRow(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        dismissButton?.invoke()
                        confirmButton()
                    }
                }
            }
        }
    }
}

/** A dot of [color] in the shape of the theme's badge: a heart, a flower, a star, a drop. */
@Composable
fun ThemedDot(color: Color, modifier: Modifier = Modifier, size: Dp = 10.dp) {
    Box(
        modifier
            .size(size)
            .background(color, LocalLook.current.badge),
    )
}
