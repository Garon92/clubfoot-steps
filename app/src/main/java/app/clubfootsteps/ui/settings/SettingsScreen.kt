package app.clubfootsteps.ui.settings

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.clubfootsteps.BuildConfig
import app.clubfootsteps.ClubfootApplication
import app.clubfootsteps.R
import app.clubfootsteps.data.AppSettings
import app.clubfootsteps.data.Backup
import app.clubfootsteps.data.ThemeMode
import app.clubfootsteps.data.WIDGET_TEXT_MAX
import app.clubfootsteps.domain.MINUTE_MS
import app.clubfootsteps.report.AppLinks
import app.clubfootsteps.report.Exports
import app.clubfootsteps.system.Alarms
import app.clubfootsteps.system.Notifications
import app.clubfootsteps.tile.BraceTileService
import app.clubfootsteps.ui.components.ActionTag
import app.clubfootsteps.ui.components.GoalPicker
import app.clubfootsteps.ui.components.IconBadge
import app.clubfootsteps.ui.components.Note
import app.clubfootsteps.ui.components.ScreenTitle
import app.clubfootsteps.ui.components.SectionTitle
import app.clubfootsteps.ui.components.ThemedCard
import app.clubfootsteps.ui.components.ThemedDialog
import app.clubfootsteps.ui.components.durationText
import app.clubfootsteps.ui.components.tagReach
import app.clubfootsteps.ui.theme.specOf
import app.clubfootsteps.widget.BraceWidget
import java.time.LocalDate

private enum class SettingsDialog {
    NAME, GOAL, DAY_START, REMINDER, THEME, GALLERY, WIDGET_TEXT, LOCK_WIDGET, RESTORE, DELETE_ALL, TILE_HELP
}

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
        item { ScreenTitle(stringResource(R.string.settings_title), Modifier.padding(top = 12.dp + tagReach(), bottom = 4.dp)) }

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
                        trailing = { ActionTag(stringResource(R.string.settings_allow)) },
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
                        trailing = { ActionTag(stringResource(R.string.settings_allow)) },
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
                SettingRow(
                    R.drawable.ic_edit,
                    stringResource(R.string.settings_widget_text),
                    settings.widgetTextOn.ifBlank { stringResource(R.string.brace_state_on) } + " · " +
                        settings.widgetTextOff.ifBlank { stringResource(R.string.brace_state_off) },
                ) { dialog = SettingsDialog.WIDGET_TEXT }
                SettingRow(R.drawable.ic_lock, stringResource(R.string.lock_widget_title), stringResource(R.string.lock_widget_desc)) {
                    dialog = SettingsDialog.LOCK_WIDGET
                }
                SettingRow(R.drawable.ic_toggle, stringResource(R.string.settings_add_tile), stringResource(R.string.settings_add_tile_desc)) {
                    if (!BraceTileService.requestAdd(context)) dialog = SettingsDialog.TILE_HELP
                }
            }
        }

        item {
            SectionTitle(stringResource(R.string.settings_appearance))
            Group {
                SettingRow(
                    R.drawable.ic_palette,
                    stringResource(R.string.settings_motif),
                    stringResource(specOf(settings.palette).name),
                    trailing = { ThemeThumbnail(settings.palette) },
                ) { dialog = SettingsDialog.GALLERY }
                SwitchRow(
                    R.drawable.ic_shapes,
                    stringResource(R.string.settings_plain_controls),
                    stringResource(R.string.settings_plain_controls_desc),
                    settings.plainControls,
                ) { on -> app.settings.update { it.copy(plainControls = on) } }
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
            Note(stringResource(R.string.settings_data_desc), Modifier.padding(bottom = 8.dp))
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
            Note(stringResource(R.string.settings_disclaimer), Modifier.padding(top = 16.dp))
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
        SettingsDialog.GALLERY -> ThemeGallery(
            selected = settings.palette,
            onSelect = { palette -> app.settings.update { it.copy(palette = palette) } },
            plain = settings.plainControls,
            onPlainChange = { on -> app.settings.update { it.copy(plainControls = on) } },
            onDismiss = { dialog = null },
        )
        SettingsDialog.WIDGET_TEXT -> WidgetTextDialog(settings.widgetTextOn, settings.widgetTextOff, onDismiss = { dialog = null }) { on, off ->
            app.settings.update { it.copy(widgetTextOn = on.trim(), widgetTextOff = off.trim()) }
            dialog = null
        }
        SettingsDialog.LOCK_WIDGET -> LockScreenWidgetDialog(onDismiss = { dialog = null })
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
        SettingsDialog.TILE_HELP -> ThemedDialog(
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

@Composable
private fun Group(content: @Composable () -> Unit) {
    ThemedCard(Modifier.fillMaxWidth()) {
        // Wavy, bumpy and stitched edges need a little room around the rows.
        Column(Modifier.padding(vertical = 6.dp)) { content() }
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
        leadingContent = { IconBadge(icon) },
        trailingContent = trailing,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp),
    ) { Text(title) }
}

@Composable
private fun SwitchRow(icon: Int, title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    ListItem(
        supportingContent = subtitle?.let { { Text(it) } },
        leadingContent = { IconBadge(icon) },
        trailingContent = { Switch(checked = checked, onCheckedChange = null) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.selectable(selected = checked, role = Role.Switch, onClick = { onChange(!checked) }),
    ) { Text(title) }
}

@Composable
private fun NameDialog(current: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(current) }
    ThemedDialog(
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
    ThemedDialog(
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
    ThemedDialog(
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

/** The widget's own text for its top line, one for braces on and one for off; empty = the usual one. */
@Composable
private fun WidgetTextDialog(on: String, off: String, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var textOn by rememberSaveable { mutableStateOf(on) }
    var textOff by rememberSaveable { mutableStateOf(off) }
    ThemedDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_widget_text)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.settings_widget_text_desc), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = textOn,
                    onValueChange = { textOn = it.take(WIDGET_TEXT_MAX) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.settings_widget_text_on)) },
                    placeholder = { Text(stringResource(R.string.brace_state_on)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = textOff,
                    onValueChange = { textOff = it.take(WIDGET_TEXT_MAX) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.settings_widget_text_off)) },
                    placeholder = { Text(stringResource(R.string.brace_state_off)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(textOn, textOff) }) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/**
 * How to get the widget onto the lock screen. Android itself has no way for an app to put it there:
 * Samsung phones need Good Lock's LockStar, phones with lock screen widgets (Pixel on Android 16 QPR2
 * and later) a setting. The widget allows the lock screen in brace_widget_info.xml.
 */
@Composable
private fun LockScreenWidgetDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val samsung = Build.MANUFACTURER.equals("samsung", ignoreCase = true)
    ThemedDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(R.drawable.ic_lock), contentDescription = null) },
        title = { Text(stringResource(R.string.lock_widget_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    stringResource(if (samsung) R.string.lock_widget_samsung else R.string.lock_widget_android),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.lock_widget_fallback),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (samsung) {
                        val store = runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, "samsungapps://ProductDetail/$GOOD_LOCK".toUri()))
                        }
                        if (store.isFailure) AppLinks.open(context, "https://galaxystore.samsung.com/detail/$GOOD_LOCK")
                    } else {
                        // The lock screen's own settings page (where Pixels switch its widgets on), else Display.
                        val lockScreen = runCatching { context.startActivity(Intent(LOCK_SCREEN_SETTINGS)) }
                        if (lockScreen.isFailure) runCatching { context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) }
                    }
                },
            ) { Text(stringResource(if (samsung) R.string.lock_widget_open_store else R.string.lock_widget_open_settings)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_ok)) } },
    )
}

private const val GOOD_LOCK = "com.samsung.android.goodlock"

/** Android's Lock screen settings page: exported by its Settings app, but not in the SDK. */
private const val LOCK_SCREEN_SETTINGS = "android.settings.LOCK_SCREEN_SETTINGS"

@Composable
private fun ConfirmDialog(text: String, confirm: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    ThemedDialog(
        onDismissRequest = onDismiss,
        text = { Text(text, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
