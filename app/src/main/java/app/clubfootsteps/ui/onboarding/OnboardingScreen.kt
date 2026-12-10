package app.clubfootsteps.ui.onboarding

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.clubfootsteps.R
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.DEFAULT_GOAL_MINUTES
import app.clubfootsteps.domain.DayClock
import app.clubfootsteps.ui.components.GoalPicker
import app.clubfootsteps.ui.components.Tag
import app.clubfootsteps.ui.components.ThemedCard
import app.clubfootsteps.ui.components.TimePickerDialog
import app.clubfootsteps.ui.theme.LocalLook
import app.clubfootsteps.util.Format
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

data class OnboardingResult(val childName: String, val goalMinutes: Int, val state: BraceState, val since: Long)

@Composable
fun OnboardingScreen(clock: DayClock, onFinish: (OnboardingResult) -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var goal by rememberSaveable { mutableIntStateOf(DEFAULT_GOAL_MINUTES) }
    var state by rememberSaveable { mutableStateOf<BraceState?>(null) }
    var since by rememberSaveable { mutableStateOf<Long?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp),
    ) {
        if (step > 0) {
            Tag(Modifier.padding(top = 16.dp)) {
                Text(
                    stringResource(R.string.onb_step, step, 2),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        AnimatedContent(
            targetState = step,
            modifier = Modifier
                .weight(1f)
                .padding(top = 12.dp),
            label = "onboarding",
        ) { current ->
            // On a card over the wallpaper, as tall as what is on it.
            ThemedCard(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(Alignment.Top),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                ) {
                    when (current) {
                        0 -> Welcome()
                        1 -> NameAndGoal(name, { name = it }, goal, { goal = it })
                        else -> CurrentState(clock, state, { state = it }, since, { since = it })
                    }
                }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (step > 0) {
                TextButton(
                    onClick = { step-- },
                    shape = LocalLook.current.corners.tag,
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                ) { Text(stringResource(R.string.action_back)) }
            }
            Spacer(Modifier.weight(1f))
            val last = step == 2
            Button(
                onClick = {
                    if (!last) {
                        step++
                    } else {
                        val chosen = state ?: return@Button
                        onFinish(OnboardingResult(name.trim(), goal, chosen, since ?: System.currentTimeMillis()))
                    }
                },
                enabled = !last || state != null,
                shape = LocalLook.current.corners.tag,
                modifier = Modifier.height(56.dp),
            ) {
                Text(
                    stringResource(
                        when (step) {
                            0 -> R.string.onb_start
                            1 -> R.string.action_continue
                            else -> R.string.onb_finish
                        },
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun Welcome() {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 32.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(132.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(painterResource(R.drawable.ic_logo_feet), contentDescription = null, modifier = Modifier.size(132.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.onb_subtitle),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        Point(R.drawable.ic_today, stringResource(R.string.onb_point_1))
        Point(R.drawable.ic_clock, stringResource(R.string.onb_point_2))
        Point(R.drawable.ic_heart, stringResource(R.string.onb_point_3))
    }
}

@Composable
private fun Point(icon: Int, text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .padding(10.dp)
                    .size(22.dp),
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun NameAndGoal(name: String, onName: (String) -> Unit, goal: Int, onGoal: (Int) -> Unit) {
    Column(Modifier.padding(top = 16.dp)) {
        Text(stringResource(R.string.onb_name_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.onb_name_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { onName(it.take(40)) },
            singleLine = true,
            placeholder = { Text(stringResource(R.string.settings_child_name_hint)) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(32.dp))
        Text(stringResource(R.string.onb_goal_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.onb_goal_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        GoalPicker(goal, onGoal)
    }
}

@Composable
private fun CurrentState(
    clock: DayClock,
    state: BraceState?,
    onState: (BraceState) -> Unit,
    since: Long?,
    onSince: (Long?) -> Unit,
) {
    val context = LocalContext.current
    var picking by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.onb_now_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(4.dp))
        ChoiceButton(stringResource(R.string.onb_yes_on), state == BraceState.ON, Modifier.fillMaxWidth()) { onState(BraceState.ON) }
        ChoiceButton(stringResource(R.string.onb_no_off), state == BraceState.OFF, Modifier.fillMaxWidth()) { onState(BraceState.OFF) }
        if (state != null) {
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.onb_since), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceButton(stringResource(R.string.onb_since_now), since == null, Modifier.weight(1f)) { onSince(null) }
                ChoiceButton(
                    since?.let { Format.moment(context, it) } ?: stringResource(R.string.forgot_pick_time),
                    since != null,
                    Modifier.weight(1f),
                ) { picking = true }
            }
            Text(
                stringResource(R.string.onb_since_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    if (picking) {
        val initial = Instant.ofEpochMilli(since ?: System.currentTimeMillis()).atZone(ZoneId.systemDefault()).toLocalTime()
        TimePickerDialog(
            title = stringResource(R.string.onb_since),
            initial = LocalTime.of(initial.hour, initial.minute),
            is24Hour = DateFormat.is24HourFormat(context),
            onDismiss = { picking = false },
            onConfirm = { time ->
                picking = false
                onSince(clock.lastOccurrence(System.currentTimeMillis(), time))
            },
        )
    }
}

@Composable
private fun ChoiceButton(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, modifier = modifier.height(56.dp), shape = RoundedCornerShape(20.dp)) {
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier.height(56.dp), shape = RoundedCornerShape(20.dp)) {
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}
