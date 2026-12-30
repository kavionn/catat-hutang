package id.catat.hutang.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import id.catat.hutang.BuildConfig
import id.catat.hutang.data.preferences.AppLanguage
import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.data.preferences.ThemeMode
import id.catat.hutang.data.preferences.UserPreferences
import id.catat.hutang.ui.i18n.AppStrings
import id.catat.hutang.ui.i18n.IndonesianStrings
import id.catat.hutang.ui.i18n.LocalAppStrings
import id.catat.hutang.ui.theme.LocalLedgerColors
import id.catat.hutang.util.BiometricAvailability
import id.catat.hutang.util.FormatUtils

internal data class BiometricSettingUiState(
    val checked: Boolean,
    val enabled: Boolean,
    val subtitle: String
)

internal fun biometricSettingUiState(
    isPinEnabled: Boolean,
    biometricEnabled: Boolean,
    availability: BiometricAvailability,
    strings: AppStrings = IndonesianStrings
): BiometricSettingUiState = when {
    !isPinEnabled -> BiometricSettingUiState(
        checked = false,
        enabled = false,
        subtitle = strings.settingsBiometricNeedPin
    )
    availability == BiometricAvailability.UNAVAILABLE -> BiometricSettingUiState(
        checked = false,
        enabled = false,
        subtitle = strings.settingsBiometricUnavailable
    )
    availability == BiometricAvailability.NOT_ENROLLED -> BiometricSettingUiState(
        checked = false,
        enabled = false,
        subtitle = strings.settingsBiometricNotEnrolled
    )
    else -> BiometricSettingUiState(
        checked = biometricEnabled,
        enabled = true,
        subtitle = if (biometricEnabled) {
            strings.settingsBiometricActiveSubtitle
        } else {
            strings.settingsBiometricInactiveSubtitle
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    biometricAvailability: BiometricAvailability,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onAutoCompleteChange: (Boolean) -> Unit,
    onReminderTimeChange: (Int, Int) -> Unit,
    onConfigurePinClick: () -> Unit,
    onDisablePinClick: () -> Unit,
    onBiometricChange: (Boolean) -> Unit,
    onExportBackupJson: (android.net.Uri) -> Unit,
    onImportBackupJson: (android.net.Uri) -> Unit,
    onExportCsv: (android.net.Uri) -> Unit,
    onReplayTourClick: () -> Unit,
    scrollToTopTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val listState = rememberLazyListState()
    var showThemeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            listState.scrollToItem(0)
        }
    }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }
    var showPinActionDialog by remember { mutableStateOf(false) }
    var showImportConfirmUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(onExportBackupJson) }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) showImportConfirmUri = uri }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> uri?.let(onExportCsv) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        Surface(color = colors.card, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            )
        }
        HorizontalDivider(color = colors.divider)

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {

        item {
            SettingsSectionLabel(strings.settingsSectionAppearance)
            SettingsCardGroup {
                SettingsRow(
                    icon = Icons.Rounded.Language,
                    title = strings.settingsLanguageTitle,
                    subtitle = strings.languageLabel(preferences.language),
                    onClick = { showLanguageDialog = true }
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 52.dp))
                SettingsRow(
                    icon = Icons.Rounded.DarkMode,
                    title = strings.settingsThemeTitle,
                    subtitle = strings.themeLabel(preferences.themeMode),
                    onClick = { showThemeDialog = true }
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 52.dp))
                SettingsRow(
                    icon = Icons.Rounded.Payments,
                    title = strings.settingsCurrencyTitle,
                    subtitle = strings.currencyLabel(preferences.currency),
                    onClick = { showCurrencyDialog = true }
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 52.dp))
                SettingsSwitchRow(
                    icon = Icons.Rounded.CheckCircleOutline,
                    title = strings.settingsAutoCompleteTitle,
                    subtitle = strings.settingsAutoCompleteSubtitle,
                    checked = preferences.autoCompleteOnFullPayment,
                    onCheckedChange = onAutoCompleteChange
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 52.dp))
                SettingsRow(
                    icon = Icons.Rounded.Alarm,
                    title = strings.settingsReminderTimeTitle,
                    subtitle = strings.reminderSettingsSubtitle(
                        FormatUtils.formatTime(preferences.reminderHour, preferences.reminderMinute)
                    ),
                    onClick = { showTimeDialog = true }
                )
            }
        }

        item {
            val biometricUi = biometricSettingUiState(
                isPinEnabled = preferences.isPinEnabled,
                biometricEnabled = preferences.biometricEnabled,
                availability = biometricAvailability,
                strings = strings
            )
            SettingsSectionLabel(strings.settingsSectionSecurity)
            SettingsCardGroup {
                SettingsRow(
                    icon = Icons.Rounded.Lock,
                    title = strings.settingsPinTitle,
                    subtitle = if (preferences.isPinEnabled) strings.settingsPinActive else strings.settingsPinInactive,
                    onClick = {
                        if (preferences.isPinEnabled) {
                            showPinActionDialog = true
                        } else {
                            onConfigurePinClick()
                        }
                    }
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 52.dp))
                SettingsSwitchRow(
                    icon = Icons.Rounded.Fingerprint,
                    title = strings.settingsBiometricTitle,
                    subtitle = biometricUi.subtitle,
                    checked = biometricUi.checked,
                    enabled = biometricUi.enabled,
                    onCheckedChange = onBiometricChange
                )
            }
        }

        item {
            SettingsSectionLabel(strings.settingsSectionBackup)
            SettingsCardGroup {
                SettingsRow(
                    icon = Icons.Rounded.Backup,
                    title = strings.settingsExportJsonTitle,
                    subtitle = strings.settingsExportJsonSubtitle,
                    onClick = { exportJsonLauncher.launch("catat-hutang-backup.json") }
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 52.dp))
                SettingsRow(
                    icon = Icons.Rounded.Restore,
                    title = strings.settingsImportJsonTitle,
                    subtitle = strings.settingsImportJsonSubtitle,
                    onClick = { importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 52.dp))
                SettingsRow(
                    icon = Icons.Rounded.Description,
                    title = strings.settingsExportCsvTitle,
                    subtitle = strings.settingsExportCsvSubtitle,
                    onClick = { exportCsvLauncher.launch("laporan-hutang-piutang.csv") }
                )
            }
        }

        item {
            SettingsSectionLabel(strings.settingsSectionHelpAbout)
            SettingsCardGroup {
                SettingsRow(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    title = strings.settingsTourTitle,
                    subtitle = strings.settingsTourSubtitle,
                    onClick = onReplayTourClick
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 52.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = colors.textSecondary
                    )
                    Column {
                        Text(
                            text = "${strings.appTitle} v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary
                        )
                        Text(
                            text = strings.settingsAboutSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }
    }

    if (showLanguageDialog) {
        SettingsOptionDialog(
            title = strings.settingsLanguageDialogTitle,
            options = AppLanguage.entries,
            selectedOption = preferences.language,
            labelFor = strings::languageLabel,
            closeLabel = strings.close,
            onSelect = { option ->
                onLanguageChange(option)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showThemeDialog) {
        SettingsOptionDialog(
            title = strings.settingsThemeDialogTitle,
            options = ThemeMode.entries,
            selectedOption = preferences.themeMode,
            labelFor = strings::themeDialogLabel,
            closeLabel = strings.close,
            onSelect = { mode ->
                onThemeModeChange(mode)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showCurrencyDialog) {
        SettingsOptionDialog(
            title = strings.settingsCurrencyDialogTitle,
            options = CurrencyOption.entries,
            selectedOption = preferences.currency,
            labelFor = strings::currencyLabel,
            closeLabel = strings.close,
            onSelect = { option ->
                onCurrencyChange(option.code)
                showCurrencyDialog = false
            },
            onDismiss = { showCurrencyDialog = false }
        )
    }

    if (showTimeDialog) {
        val timeState = rememberTimePickerState(
            initialHour = preferences.reminderHour,
            initialMinute = preferences.reminderMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimeDialog = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = colors.dialogSurface,
            title = { Text(strings.settingsReminderDialogTitle) },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onReminderTimeChange(timeState.hour, timeState.minute)
                        showTimeDialog = false
                    }
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showTimeDialog = false }) {
                    Text(strings.cancel, color = colors.textSecondary)
                }
            }
        )
    }

    if (showPinActionDialog) {
        AlertDialog(
            onDismissRequest = { showPinActionDialog = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = colors.dialogSurface,
            title = { Text(strings.settingsPinDialogTitle) },
            text = { Text(strings.settingsPinDialogBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPinActionDialog = false
                        onConfigurePinClick()
                    }
                ) { Text(strings.settingsPinChange) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPinActionDialog = false
                        onDisablePinClick()
                    }
                ) { Text(strings.settingsPinDisable, color = colors.sisaFg) }
            }
        )
    }

    showImportConfirmUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { showImportConfirmUri = null },
            shape = RoundedCornerShape(16.dp),
            containerColor = colors.dialogSurface,
            title = { Text(strings.settingsImportDialogTitle) },
            text = { Text(strings.settingsImportDialogBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onImportBackupJson(uri)
                        showImportConfirmUri = null
                    }
                ) { Text(strings.settingsImportConfirm) }
            },
            dismissButton = {
                TextButton(onClick = { showImportConfirmUri = null }) {
                    Text(strings.cancel, color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun <T> SettingsOptionDialog(
    title: String,
    options: List<T>,
    selectedOption: T,
    labelFor: (T) -> String,
    closeLabel: String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLedgerColors.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = colors.dialogSurface,
            border = BorderStroke(1.dp, colors.cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    options.forEach { option ->
                        val selected = option == selectedOption
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) colors.primary.copy(alpha = 0.09f) else Color.Transparent
                                )
                                .selectable(
                                    selected = selected,
                                    onClick = { onSelect(option) },
                                    role = Role.RadioButton
                                )
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = colors.primary,
                                    unselectedColor = colors.inputBorder
                                )
                            )
                            Spacer(modifier = Modifier.size(10.dp))
                            Text(
                                text = labelFor(option),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(closeLabel, color = colors.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCardGroup(
    content: @Composable () -> Unit
) {
    val colors = LocalLedgerColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    val colors = LocalLedgerColors.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = colors.textMuted,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = LocalLedgerColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = colors.textSecondary)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = colors.textMuted
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalLedgerColors.current
    val iconTint = if (enabled) colors.textSecondary else colors.textMuted
    val titleColor = if (enabled) colors.textPrimary else colors.textMuted
    val subtitleColor = if (enabled) colors.textSecondary else colors.textMuted
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = iconTint)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = titleColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = subtitleColor
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}
