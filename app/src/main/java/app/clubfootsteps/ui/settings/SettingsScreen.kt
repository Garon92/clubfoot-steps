package app.clubfootsteps.ui.settings

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.clubfootsteps.BuildConfig
import app.clubfootsteps.ClubfootApplication
import app.clubfootsteps.R
import app.clubfootsteps.data.AppSettings
import app.clubfootsteps.data.Backup
import app.clubfootsteps.data.ColorPalette
import app.clubfootsteps.data.ThemeMode
import app.clubfootsteps.domain.MINUTE_MS
import app.clubfootsteps.report.AppLinks
import app.clubfootsteps.report.Exports
import app.clubfootsteps.system.Alarms
import app.clubfootsteps.system.Notifications
import app.clubfootsteps.tile.BraceTileService
import app.clubfootsteps.ui.components.GoalPicker
import app.clubfootsteps.ui.components.SectionTitle
import app.clubfootsteps.ui.components.durationText
import app.clubfootsteps.ui.theme.LocalDarkTheme
import app.clubfootsteps.ui.theme.LocalStatusColors
import app.clubfootsteps.ui.theme.tonesOf
import app.clubfootsteps.widget.BraceWidget
import java.time.LocalDate

private enum class SettingsDialog { NAME, GOAL, DAY_START, REMINDER, THEME, RESTORE, DELETE_ALL, TILE_HELP }

@Composable
fun SettingsScreen(
    app: ClubfootApplication,
    settings: AppSettings,
    goalMinutes: Int,
    showMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    var dialog by rememberSaveable { mutableStateOf<SettingsDialog?>(null) }
    var pendingRestore by remember { mutableStateOf<Backup.Contents?>(null) }

    // Permissions can change in system settings; re-check whenever the screen comes back.
    var resumeTick by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        resumeTick++
        onPauseOrDispose { }
    }
    val canNotify = remember(resumeTick) { Notifications.canPost(context) }
    val exactAllowed = remember(resumeTick) { Alarms.canScheduleExact(context) }

    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        resumeTick++
    }
    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(Backup.toJson(app.repository.data.value, app.settings.value).toByteArray())
                }
            }.onSuccess { showMessage(resources.getString(R.string.settings_backup_done)) }
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val contents = runCatching {
                val text = context.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() } ?: ""
                Backup.fromJson(text, app.settings.value)
            }.getOrNull()
            if (contents == null) {
                showMessage(resources.getString(R.string.settings_restore_error))
            } else {
                pendingRestore = contents
                dialog = SettingsDialog.RESTORE
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
    ) {
        item {
            Text(
                stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 4.dp, top = 20.dp, bottom = 4.dp),
            )
        }

        item {
            SectionTitle(stringResource(R.string.settings_child))
            Group {
                SettingRow(R.drawable.ic_person, stringResource(R.string.settings_child_name), settings.childName.ifBlank { stringResource(R.string.settings_not_set) }) {
                    dialog = SettingsDialog.NAME
                }
            }
        }

        item {
            SectionTitle(stringResource(R.string.settings_schedule))
            Group {
                SettingRow(R.drawable.ic_flag, stringResource(R.string.settings_goal), stringResource(R.string.settings_goal_value, durationText(goalMinutes * MINUTE_MS))) {
                    dialog = SettingsDialog.GOAL
                }
                SettingRow(R.drawable.ic_sun, stringResource(R.string.settings_day_start), "%d:00".format(settings.dayStartHour)) {
                    dialog = SettingsDialog.DAY_START
                }
            }
        }

        item {
            SectionTitle(stringResource(R.string.settings_reminders))
            Group {
                if (!canNotify) {
                    SettingRow(
                        R.drawable.ic_warning,
                        stringResource(R.string.settings_notifications_off),
                        stringResource(R.string.settings_notifications_off_desc),
                        trailing = { Text(stringResource(R.string.settings_allow), color = MaterialTheme.colorScheme.primary) },
                    ) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || resumeTick > 1) {
                            context.startActivity(
                                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                            )
                        }
                    }
                }
                if (!exactAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    SettingRow(
                        R.drawable.ic_alarm,
                        stringResource(R.string.settings_exact),
                        stringResource(R.string.settings_exact_desc),
                        trailing = { Text(stringResource(R.string.settings_allow), color = MaterialTheme.colorScheme.primary) },
                    ) {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:${context.packageName}".toUri()),
                            )
                        }
                    }
                }
                SettingRow(
                    R.drawable.ic_bell,
                    stringResource(R.string.settings_remind_before),
                    if (settings.reminderMinutes == 0) {
                        stringResource(R.string.settings_remind_off)
                    } else {
                        stringResource(R.string.settings_remind_minutes, settings.reminderMinutes)
                    },
                ) { dialog = SettingsDialog.REMINDER }
                SwitchRow(R.drawable.ic_alarm, stringResource(R.string.settings_notify_limit), null, settings.notifyAtLimit) { on ->
                    app.settings.update { it.copy(notifyAtLimit = on) }
                }
                SwitchRow(
                    R.drawable.ic_today,
                    stringResource(R.string.settings_ongoing),
                    stringResource(R.string.settings_ongoing_desc),
                    settings.ongoingNotification,
                ) { on -> app.settings.update { it.copy(ongoingNotification = on) } }
            }
        }

        item {
            SectionTitle(stringResource(R.string.settings_quick))
            Group {
                SettingRow(R.drawable.ic_widgets, stringResource(R.string.settings_add_widget), stringResource(R.string.settings_add_widget_desc)) {
                    BraceWidget.requestPin(context)
                }
                SettingRow(R.drawable.ic_toggle, stringResource(R.string.settings_add_tile), stringResource(R.string.settings_add_tile_desc)) {
                    if (!BraceTileService.requestAdd(context)) dialog = SettingsDialog.TILE_HELP
                }
            }
        }

        item {
            SectionTitle(stringResource(R.string.settings_appearance))
            Group {
                PalettePicker(settings.palette) { palette -> app.settings.update { it.copy(palette = palette) } }
                SettingRow(
                    R.drawable.ic_contrast,
                    stringResource(R.string.settings_theme),
                    stringResource(themeLabel(settings.theme)),
                ) { dialog = SettingsDialog.THEME }
                SettingRow(R.drawable.ic_language, stringResource(R.string.settings_language), stringResource(R.string.settings_language_desc)) {
                    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Intent(Settings.ACTION_APP_LOCALE_SETTINGS, "package:${context.packageName}".toUri())
                    } else {
                        Intent(Settings.ACTION_LOCALE_SETTINGS)
                    }
                    runCatching { context.startActivity(intent) }
                }
            }
        }

        item {
            SectionTitle(stringResource(R.string.settings_data))
            Text(
                stringResource(R.string.settings_data_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
            )
            Group {
                SettingRow(R.drawable.ic_download, stringResource(R.string.settings_backup), stringResource(R.string.settings_backup_desc)) {
                    backupLauncher.launch("clubfoot-steps-backup-${LocalDate.now()}.json")
                }
                SettingRow(R.drawable.ic_upload, stringResource(R.string.settings_restore), null) {
                    restoreLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
                }
                SettingRow(R.drawable.ic_document, stringResource(R.string.settings_export_csv), null) {
                    val file = Exports.csv(context, app.repository.tracker(), System.currentTimeMillis())
                    Exports.share(context, file, "text/csv", resources.getString(R.string.settings_export_csv))
                }
                SettingRow(R.drawable.ic_delete, stringResource(R.string.settings_delete_all), null) {
                    dialog = SettingsDialog.DELETE_ALL
                }
            }
        }

        item {
            SectionTitle(stringResource(R.string.settings_about))
            Group {
                SettingRow(R.drawable.ic_heart, stringResource(R.string.app_name), stringResource(R.string.settings_about_free) + "\n" + stringResource(R.string.settings_version, "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")) {}
                SettingRow(R.drawable.ic_code, stringResource(R.string.settings_source), AppLinks.SOURCE.removePrefix("https://")) {
                    AppLinks.open(context, AppLinks.SOURCE)
                }
                SettingRow(R.drawable.ic_shield, stringResource(R.string.settings_privacy), null) {
                    AppLinks.open(context, AppLinks.PRIVACY)
                }
            }
            Text(
                stringResource(R.string.settings_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, top = 16.dp, end = 4.dp),
            )
        }
    }

    when (dialog) {
        SettingsDialog.NAME -> NameDialog(settings.childName, onDismiss = { dialog = null }) { name ->
            app.settings.update { it.copy(childName = name.trim()) }
            dialog = null
        }
        SettingsDialog.GOAL -> GoalDialog(goalMinutes, onDismiss = { dialog = null }) { minutes ->
            app.repository.setGoal(minutes, app.repository.clock().dayOf(System.currentTimeMillis()))
            dialog = null
        }
        SettingsDialog.DAY_START -> ChoiceDialog(
            title = stringResource(R.string.settings_day_start),
            description = stringResource(R.string.settings_day_start_desc),
            options = (0..23).map { it to "%d:00".format(it) },
            selected = settings.dayStartHour,
            onDismiss = { dialog = null },
        ) { hour ->
            app.settings.update { it.copy(dayStartHour = hour) }
            dialog = null
        }
        SettingsDialog.REMINDER -> ChoiceDialog(
            title = stringResource(R.string.settings_remind_before),
            description = null,
            options = listOf(0, 5, 10, 15, 30, 60).map {
                it to if (it == 0) stringResource(R.string.settings_remind_off) else stringResource(R.string.settings_remind_minutes, it)
            },
            selected = settings.reminderMinutes,
            onDismiss = { dialog = null },
        ) { minutes ->
            app.settings.update { it.copy(reminderMinutes = minutes) }
            dialog = null
        }
        SettingsDialog.THEME -> ChoiceDialog(
            title = stringResource(R.string.settings_theme),
            description = null,
            options = ThemeMode.entries.map { it to stringResource(themeLabel(it)) },
            selected = settings.theme,
            onDismiss = { dialog = null },
        ) { mode ->
            app.settings.update { it.copy(theme = mode) }
            dialog = null
        }
        SettingsDialog.RESTORE -> ConfirmDialog(
            text = stringResource(R.string.settings_restore_q),
            confirm = stringResource(R.string.settings_restore),
            onDismiss = {
                pendingRestore = null
                dialog = null
            },
        ) {
            pendingRestore?.let { contents ->
                app.repository.replaceAll(contents.data.events, contents.data.goals)
                app.settings.update { contents.settings }
                showMessage(resources.getString(R.string.settings_restore_done))
            }
            pendingRestore = null
            dialog = null
        }
        SettingsDialog.DELETE_ALL -> ConfirmDialog(
            text = stringResource(R.string.settings_delete_all_q),
            confirm = stringResource(R.string.action_delete),
            onDismiss = { dialog = null },
        ) {
            dialog = null
            app.repository.clearAll()
            app.settings.reset()
        }
        SettingsDialog.TILE_HELP -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(stringResource(R.string.settings_add_tile)) },
            text = { Text(stringResource(R.string.settings_add_tile_manual)) },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text(stringResource(R.string.action_ok)) } },
        )
        null -> Unit
    }
}

private fun themeLabel(mode: ThemeMode) = when (mode) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

private fun paletteLabel(palette: ColorPalette) = when (palette) {
    ColorPalette.FOREST -> R.string.palette_forest
    ColorPalette.MINT -> R.string.palette_mint
    ColorPalette.OCEAN -> R.string.palette_ocean
    ColorPalette.LAVENDER -> R.string.palette_lavender
    ColorPalette.RASPBERRY -> R.string.palette_raspberry
}

/** The palettes as a row of circles; a tap recolours the app right away. */
@Composable
private fun PalettePicker(selected: ColorPalette, onSelect: (ColorPalette) -> Unit) {
    Column(Modifier.padding(bottom = 12.dp)) {
        ListItem(
            supportingContent = { Text(stringResource(paletteLabel(selected))) },
            leadingContent = { Icon(painterResource(R.drawable.ic_palette), contentDescription = null, modifier = Modifier.size(24.dp)) },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) { Text(stringResource(R.string.settings_colors)) }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            ColorPalette.entries.forEach { palette ->
                PaletteSwatch(palette, selected = palette == selected) { onSelect(palette) }
            }
        }
    }
}

/** One palette: its own colour on top, below the orange of a break and the palette's light tint. */
@Composable
private fun PaletteSwatch(palette: ColorPalette, selected: Boolean, onClick: () -> Unit) {
    val tones = tonesOf(palette, LocalDarkTheme.current)
    val off = LocalStatusColors.current.off
    val edge = MaterialTheme.colorScheme.outlineVariant
    val ring = MaterialTheme.colorScheme.onSurface
    val label = stringResource(paletteLabel(palette))
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2 - (if (selected) 6.dp else 3.dp).toPx()
            val topLeft = Offset(center.x - radius, center.y - radius)
            val disc = Size(radius * 2, radius * 2)
            drawArc(tones.primary, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = topLeft, size = disc)
            drawArc(off, startAngle = 90f, sweepAngle = 90f, useCenter = true, topLeft = topLeft, size = disc)
            drawArc(tones.onStateContainer, startAngle = 0f, sweepAngle = 90f, useCenter = true, topLeft = topLeft, size = disc)
            drawCircle(edge, radius = radius, style = Stroke(1.dp.toPx()))
            if (selected) {
                val width = 2.dp.toPx()
                drawCircle(ring, radius = size.minDimension / 2 - width / 2, style = Stroke(width))
            }
        }
        if (selected) {
            Icon(
                painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = tones.onPrimary,
                modifier = Modifier
                    .size(22.dp)
                    .background(tones.primary, CircleShape)
                    .padding(3.dp),
            )
        }
    }
}

@Composable
private fun Group(content: @Composable () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingRow(
    icon: Int,
    title: String,
    subtitle: String?,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    ListItem(
        supportingContent = subtitle?.let { { Text(it) } },
        leadingContent = { Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp)) },
        trailingContent = trailing,
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp),
    ) { Text(title) }
}

@Composable
private fun SwitchRow(icon: Int, title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    ListItem(
        supportingContent = subtitle?.let { { Text(it) } },
        leadingContent = { Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp)) },
        trailingContent = { Switch(checked = checked, onCheckedChange = null) },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.selectable(selected = checked, role = Role.Switch, onClick = { onChange(!checked) }),
    ) { Text(title) }
}

@Composable
private fun NameDialog(current: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_child_name)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(40) },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.settings_child_name_hint)) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = { TextButton(onClick = { onSave(name) }) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun GoalDialog(current: Int, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    var minutes by rememberSaveable { mutableIntStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.goal_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.goal_desc), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                GoalPicker(minutes, onChange = { minutes = it })
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.goal_applies_from_today),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(minutes) }) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun <T> ChoiceDialog(
    title: String,
    description: String?,
    options: List<Pair<T, String>>,
    selected: T,
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                description?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                }
                options.forEach { (value, label) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(selected = value == selected, role = Role.RadioButton, onClick = { onSelect(value) })
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                    ) {
                        RadioButton(selected = value == selected, onClick = null)
                        Spacer(Modifier.size(12.dp))
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun ConfirmDialog(text: String, confirm: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(text, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
