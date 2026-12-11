package app.clubfootsteps.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.clubfootsteps.R
import app.clubfootsteps.domain.MINUTE_MS
import app.clubfootsteps.ui.theme.LocalLook

private val PRESET_HOURS = listOf(23, 22, 20, 18, 16, 14, 12)

/** Common schedules as chips, plus a ±30 min stepper for anything else. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalPicker(minutes: Int, onChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    val look = LocalLook.current
    Column(modifier) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PRESET_HOURS.forEach { hours ->
                FilterChip(
                    selected = minutes == hours * 60,
                    onClick = { onChange(hours * 60) },
                    label = { Text(stringResource(R.string.duration_h, hours)) },
                    shape = look.corners.tag,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.goal_custom),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            FilledTonalIconButton(onClick = { onChange((minutes - 30).coerceAtLeast(60)) }, shape = look.badge) {
                Icon(painterResource(R.drawable.ic_remove), contentDescription = "−30 min", Modifier.offset(y = 40.dp * look.badgeDrop))
            }
            Text(
                durationText(minutes * MINUTE_MS),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 140.dp),
            )
            FilledTonalIconButton(onClick = { onChange((minutes + 30).coerceAtMost(24 * 60 - 30)) }, shape = look.badge) {
                Icon(painterResource(R.drawable.ic_add), contentDescription = "+30 min", Modifier.offset(y = 40.dp * look.badgeDrop))
            }
        }
    }
}
