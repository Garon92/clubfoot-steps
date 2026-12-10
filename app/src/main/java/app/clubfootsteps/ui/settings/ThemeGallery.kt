package app.clubfootsteps.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.clubfootsteps.R
import app.clubfootsteps.data.ColorPalette
import app.clubfootsteps.ui.components.SectionTitle
import app.clubfootsteps.ui.theme.LocalDarkTheme
import app.clubfootsteps.ui.theme.ThemedBackground
import app.clubfootsteps.ui.theme.backdropOf
import app.clubfootsteps.ui.theme.colorSchemeOf
import app.clubfootsteps.ui.theme.drawPatternSign
import app.clubfootsteps.ui.theme.hasPicture
import app.clubfootsteps.ui.theme.specOf
import app.clubfootsteps.ui.theme.tonesOf

/**
 * All themes as small previews, plain colours first, then the ones with a picture. A tap applies the
 * theme at once (the gallery recolours too); the back arrow closes it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeGallery(selected: ColorPalette, onSelect: (ColorPalette) -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column {
                TopAppBar(
                    title = { Text(stringResource(R.string.settings_motif)) },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.action_back))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                )
                val (pictures, plain) = remember { ColorPalette.entries.partition { it.hasPicture } }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) { SectionTitle(stringResource(R.string.settings_colors)) }
                    items(plain, key = { it.name }) { ThemeCard(it, it == selected) { onSelect(it) } }
                    item(span = { GridItemSpan(maxLineSpan) }) { SectionTitle(stringResource(R.string.theme_with_pictures)) }
                    items(pictures, key = { it.name }) { ThemeCard(it, it == selected) { onSelect(it) } }
                }
            }
        }
    }
}

/** A theme in miniature: its background and picture, the ring, a button and the navigation bar. */
@Composable
private fun ThemeCard(palette: ColorPalette, selected: Boolean, onClick: () -> Unit) {
    val dark = LocalDarkTheme.current
    val scheme = remember(palette, dark) { colorSchemeOf(palette, dark) }
    val tones = remember(palette, dark) { tonesOf(palette, dark) }
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .clip(shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(bottom = 4.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1.2f)
                .clip(shape)
                .border(
                    width = if (selected) 3.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    shape = shape,
                ),
        ) {
            ThemedBackground(Modifier.matchParentSize(), palette = palette, scale = 0.7f)
            Column(
                Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Canvas(Modifier.size(44.dp)) {
                    val width = 6.dp.toPx()
                    val inset = width / 2
                    val arc = Size(size.width - width, size.height - width)
                    drawArc(tones.track, 0f, 360f, false, Offset(inset, inset), arc, style = Stroke(width))
                    drawArc(tones.primary, -90f, 250f, false, Offset(inset, inset), arc, style = Stroke(width, cap = StrokeCap.Round))
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .size(width = 64.dp, height = 18.dp)
                        .background(scheme.primary, CircleShape),
                )
            }
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(22.dp)
                    .background(scheme.surfaceContainer),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(width = 28.dp, height = 12.dp).background(scheme.secondaryContainer, CircleShape))
                Box(Modifier.size(10.dp).background(scheme.onSurfaceVariant.copy(alpha = 0.45f), CircleShape))
                Box(Modifier.size(10.dp).background(scheme.onSurfaceVariant.copy(alpha = 0.45f), CircleShape))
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
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 6.dp, top = 6.dp, end = 6.dp),
        )
    }
}

/**
 * The chosen theme, small, on its background: a dot of the palette's colour, or for a theme with a picture
 * one of its motifs (or its lines) in that colour.
 */
@Composable
fun ThemeThumbnail(palette: ColorPalette, modifier: Modifier = Modifier) {
    val dark = LocalDarkTheme.current
    val tones = remember(palette, dark) { tonesOf(palette, dark) }
    val backdrop = remember(palette, dark) { backdropOf(palette, dark) }
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier
            .size(44.dp)
            .clip(shape)
            .background(backdrop.color)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
        contentAlignment = Alignment.Center,
    ) {
        val pattern = backdrop.pattern
        if (pattern == null) {
            Box(Modifier.size(18.dp).background(tones.primary, CircleShape))
        } else {
            Canvas(Modifier.matchParentSize()) { drawPatternSign(pattern, tones.primary, backdrop.color, scale = 0.55f) }
        }
    }
}
