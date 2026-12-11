package app.clubfootsteps.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import app.clubfootsteps.R
import app.clubfootsteps.data.ColorPalette
import app.clubfootsteps.ui.components.SectionTitle
import app.clubfootsteps.ui.components.ThemedCard
import app.clubfootsteps.ui.components.cardAlpha
import app.clubfootsteps.ui.components.plate
import app.clubfootsteps.ui.theme.ButtonGeometry
import app.clubfootsteps.ui.theme.ButtonInk
import app.clubfootsteps.ui.theme.ButtonOutline
import app.clubfootsteps.ui.theme.LocalDarkTheme
import app.clubfootsteps.ui.theme.RingGeometry
import app.clubfootsteps.ui.theme.ThemeGroup
import app.clubfootsteps.ui.theme.ThemedBackground
import app.clubfootsteps.ui.theme.colorSchemeOf
import app.clubfootsteps.ui.theme.drawButton
import app.clubfootsteps.ui.theme.drawRing
import app.clubfootsteps.ui.theme.googleFamily
import app.clubfootsteps.ui.theme.lookOf
import app.clubfootsteps.ui.theme.plateFactor
import app.clubfootsteps.ui.theme.skinOf
import app.clubfootsteps.ui.theme.specOf
import app.clubfootsteps.ui.theme.tonesOf

/**
 * All themes as small previews, in groups (nature, fruit, the sea, …), under the switch for ordinary
 * buttons and frames. A tap applies the theme at once (the gallery takes it on too); the back arrow closes it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeGallery(
    selected: ColorPalette,
    onSelect: (ColorPalette) -> Unit,
    plain: Boolean,
    onPlainChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        // Over the whole screen, behind the status and navigation bars too; their icons dark by day, as the
        // bar at the top and the wallpaper are light then.
        val dark = LocalDarkTheme.current
        val view = LocalView.current
        val window = (view.parent as? DialogWindowProvider)?.window
        if (window != null) {
            SideEffect {
                WindowCompat.getInsetsController(window, view).run {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
        }
        // Behind the previews, the chosen theme's own wallpaper.
        ThemedBackground(Modifier.fillMaxSize()) {
            Column {
                TopAppBar(
                    title = { Text(stringResource(R.string.settings_motif)) },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.action_back))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
                    ),
                )
                val groups = remember { ThemeGroup.entries.map { group -> group to ColorPalette.entries.filter { lookOf(it).group == group } } }
                val navigation = WindowInsets.navigationBars
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    modifier = Modifier.windowInsetsPadding(navigation.only(WindowInsetsSides.Horizontal)),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 24.dp + navigation.asPaddingValues().calculateBottomPadding(),
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "plain", span = { GridItemSpan(maxLineSpan) }) { PlainSwitch(plain, onPlainChange) }
                    for ((group, palettes) in groups) {
                        item(key = group.name, span = { GridItemSpan(maxLineSpan) }) {
                            Box { SectionTitle(stringResource(group.title)) }
                        }
                        items(palettes, key = { it.name }) { ThemeCard(it, it == selected, plain) { onSelect(it) } }
                    }
                }
            }
        }
    }
}

/** Ordinary buttons and frames in the themes' colours, or the themes' own shapes and pictures. */
@Composable
private fun PlainSwitch(plain: Boolean, onChange: (Boolean) -> Unit) {
    ThemedCard(Modifier.padding(top = 12.dp)) {
        Row(
            Modifier
                .toggleable(value = plain, role = Role.Switch, onValueChange = onChange)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.settings_plain_controls), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.settings_plain_controls_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(checked = plain, onCheckedChange = null)
        }
    }
}

/**
 * A theme in miniature: its wallpaper, the ring on its plate, a button and the navigation bar in its shapes
 * (or ordinary ones, [plain]), and its name in its own font.
 */
@Composable
private fun ThemeCard(palette: ColorPalette, selected: Boolean, plain: Boolean, onClick: () -> Unit) {
    val dark = LocalDarkTheme.current
    val scheme = remember(palette, dark) { colorSchemeOf(palette, dark) }
    val tones = remember(palette, dark) { tonesOf(palette, dark) }
    val look = lookOf(palette, plain)
    val skin = skinOf(palette, plain)
    val preview = look.corners.tile
    ThemedCard(
        Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        small = true,
    ) {
        Column(Modifier.padding(6.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.9f)
                    .clip(preview)
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = preview,
                    ),
            ) {
                ThemedBackground(Modifier.matchParentSize(), palette = palette, scale = 0.42f)
                Column(
                    Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val plate = scheme.surfaceContainerLow.copy(alpha = cardAlpha(dark))
                    // The theme's ring and button, small.
                    Spacer(
                        Modifier
                            .size(46.dp)
                            .plate(look.plate, look.plateFactor, plate, scheme.outlineVariant)
                            .drawWithCache {
                                val ring = RingGeometry(skin.ring, size, 6.dp.toPx())
                                onDrawBehind { drawRing(ring, 0.7f, tones.primary, tones.track, scheme.surfaceContainerLow, dark) }
                            },
                    )
                    Spacer(Modifier.height(14.dp))
                    Spacer(
                        Modifier
                            .size(width = 90.dp, height = 24.dp)
                            .drawWithCache {
                                val button = ButtonGeometry(skin.button, decor = true, size)
                                val ink = ButtonInk(scheme.primary, scheme.onPrimary, dark, skin.button.outline == ButtonOutline.BUBBLES)
                                onDrawBehind { drawButton(button, ink, Rect.Zero, 0f) }
                            },
                    )
                }
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(6.dp)
                        .fillMaxWidth()
                        .height(24.dp)
                        .background(scheme.surfaceContainer.copy(alpha = 0.95f), look.corners.bar),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(16.dp).background(scheme.secondaryContainer, look.badge))
                    Box(Modifier.size(8.dp).background(scheme.onSurfaceVariant.copy(alpha = 0.45f), CircleShape))
                    Box(Modifier.size(8.dp).background(scheme.onSurfaceVariant.copy(alpha = 0.45f), CircleShape))
                }
                if (selected) {
                    Icon(
                        painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = scheme.onPrimary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(24.dp)
                            .background(scheme.primary, CircleShape)
                            .padding(3.dp),
                    )
                }
            }
            Text(
                stringResource(specOf(palette).name),
                style = MaterialTheme.typography.titleMedium.let {
                    it.copy(
                        fontFamily = googleFamily(look.font.name, look.font.weight),
                        fontWeight = look.font.weight,
                        fontSize = it.fontSize * look.font.scale,
                    )
                },
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 6.dp, top = 6.dp, end = 6.dp, bottom = 2.dp),
            )
        }
    }
}

/** The chosen theme, small: its wallpaper. */
@Composable
fun ThemeThumbnail(palette: ColorPalette, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    ThemedBackground(
        modifier
            .size(44.dp)
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
        palette = palette,
        scale = 0.3f,
    )
}
