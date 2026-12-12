package com.cuya.daily.feature.profile

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.preferences.UserPreferences
import com.cuya.daily.core.ui.components.CuyaChoiceOptionCard
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaFilterChip
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaSectionHeader
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.strings.LocalExperienceStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing
import com.cuya.daily.core.ui.theme.LocalReaderFontScale
import com.cuya.daily.core.ui.theme.createEditorialQuoteStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: ProfileAndSettingsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }

    val successState = uiState as? ProfileSettingsUiState.Success
    val actionError = successState?.actionError
    val preferencesResetAtMs = successState?.preferencesResetAtMs
    val privateDataClearedAtMs = successState?.privateDataClearedAtMs

    LaunchedEffect(actionError) {
        if (!actionError.isNullOrBlank()) {
            snackbarHostState.showSnackbar(actionError)
            viewModel.dismissActionError()
        }
    }

    LaunchedEffect(preferencesResetAtMs) {
        if (preferencesResetAtMs != null) {
            snackbarHostState.showSnackbar(strings.settingsPreferencesResetNotice)
            viewModel.dismissPreferencesResetNotice()
        }
    }

    LaunchedEffect(privateDataClearedAtMs) {
        if (privateDataClearedAtMs != null) {
            snackbarHostState.showSnackbar(strings.privateDataClearedNotice)
            viewModel.dismissPrivateDataClearedNotice()
        }
    }

    SettingsScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRetry = viewModel::retry,
        onSetLanguage = viewModel::setLanguage,
        onSetThemeMode = viewModel::setThemeMode,
        onSetReaderFontScale = viewModel::setReaderFontScale,
        onSetOnlineExplorerOptIn = viewModel::setOnlineExplorerOptIn,
        onSetAiCompanionOptIn = viewModel::setAiCompanionOptIn,
        onResetPreferences = viewModel::resetPreferencesToDefault,
        onRequestWipe = viewModel::requestWipePrivateData,
        onCancelWipe = viewModel::cancelWipePrivateData,
        onConfirmWipe = viewModel::confirmWipePrivateData,
        onSetLearnerName = viewModel::setLearnerName,
        onSetDailyGoalMinutes = viewModel::setDailyGoalMinutes,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreenContent(
    uiState: ProfileSettingsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetReaderFontScale: (Float) -> Unit,
    onSetOnlineExplorerOptIn: (Boolean) -> Unit,
    onSetAiCompanionOptIn: (Boolean) -> Unit,
    onResetPreferences: () -> Unit,
    onRequestWipe: () -> Unit,
    onCancelWipe: () -> Unit,
    onConfirmWipe: () -> Unit,
    modifier: Modifier = Modifier,
    onSetLearnerName: (String) -> Unit = {},
    onSetDailyGoalMinutes: (Int) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = strings.settingsTitle) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.sizeIn(
                            minWidth = CuyaSpacing.MinTouchTarget,
                            minHeight = CuyaSpacing.MinTouchTarget
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = strings.backCd
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        when (val state = uiState) {
            ProfileSettingsUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.Center
                ) {
                    CuyaLoadingState()
                }
            }

            is ProfileSettingsUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.Center
                ) {
                    CuyaErrorState(
                        message = state.message,
                        onRetry = onRetry
                    )
                }
            }

            is ProfileSettingsUiState.Success -> {
                if (state.isConfirmingWipe) {
                    AlertDialog(
                        onDismissRequest = onCancelWipe,
                        title = { Text(text = strings.settingsDeleteDialogTitle) },
                        text = { Text(text = strings.settingsDeleteDialogBody) },
                        confirmButton = {
                            TextButton(
                                onClick = onConfirmWipe,
                                enabled = !state.isProcessing,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text(text = strings.settingsDeleteDialogConfirm)
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = onCancelWipe,
                                enabled = !state.isProcessing
                            ) {
                                Text(text = strings.settingsDeleteDialogCancel)
                            }
                        }
                    )
                }

                val prefs = state.preferences
                var nameDraft by rememberSaveable(prefs.learnerName) {
                    mutableStateOf(prefs.learnerName)
                }
                val fontScale = LocalReaderFontScale.current
                val editorialSampleStyle = createEditorialQuoteStyle(fontScale)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Large)
                ) {
                    item(key = "personal_goal_section") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(CuyaSpacing.Default),
                                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                            ) {
                                Text(
                                    text = exp.profileLearnerNameLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                OutlinedTextField(
                                    value = nameDraft,
                                    onValueChange = {
                                        nameDraft = it
                                        onSetLearnerName(it)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                    placeholder = { Text(text = exp.profileLearnerNamePlaceholder) },
                                    shape = MaterialTheme.shapes.medium
                                )
                                Text(
                                    text = exp.profileDailyGoalTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                                ) {
                                    UserPreferences.SUPPORTED_DAILY_GOALS.forEach { goal ->
                                        CuyaFilterChip(
                                            selected = prefs.dailyGoalMinutes == goal,
                                            label = exp.profileDailyGoalOptionFormat.replace("%d", goal.toString()),
                                            onClick = { onSetDailyGoalMinutes(goal) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "language_section") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                            CuyaSectionHeader(title = strings.settingsLanguageSection)
                            Spacer(modifier = Modifier.height(CuyaSpacing.ExtraSmall))
                            CuyaChoiceOptionCard(
                                text = strings.languageIndonesian,
                                selected = prefs.language == AppLanguage.INDONESIAN,
                                onSelect = { onSetLanguage(AppLanguage.INDONESIAN) }
                            )
                            CuyaChoiceOptionCard(
                                text = strings.languageEnglish,
                                selected = prefs.language == AppLanguage.ENGLISH,
                                onSelect = { onSetLanguage(AppLanguage.ENGLISH) }
                            )
                        }
                    }

                    item(key = "appearance_section") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                            CuyaSectionHeader(title = strings.settingsAppearanceSection)
                            Spacer(modifier = Modifier.height(CuyaSpacing.ExtraSmall))
                            CuyaChoiceOptionCard(
                                text = strings.themeSystem,
                                selected = prefs.themeMode == ThemeMode.SYSTEM,
                                onSelect = { onSetThemeMode(ThemeMode.SYSTEM) }
                            )
                            CuyaChoiceOptionCard(
                                text = strings.themeLight,
                                selected = prefs.themeMode == ThemeMode.LIGHT,
                                onSelect = { onSetThemeMode(ThemeMode.LIGHT) }
                            )
                            CuyaChoiceOptionCard(
                                text = strings.themeDark,
                                selected = prefs.themeMode == ThemeMode.DARK,
                                onSelect = { onSetThemeMode(ThemeMode.DARK) }
                            )
                        }
                    }

                    item(key = "font_scale_section") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(CuyaSpacing.Default),
                                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.settingsReaderFontSection,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = CuyaSpacing.Small)
                                    )
                                    Text(
                                        text = strings.formatFontScale(prefs.readerFontScale),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                val fontScaleLabel = strings.formatFontScale(prefs.readerFontScale)
                                Slider(
                                    value = prefs.readerFontScale,
                                    onValueChange = onSetReaderFontScale,
                                    valueRange = UserPreferences.MIN_FONT_SCALE..UserPreferences.MAX_FONT_SCALE,
                                    steps = 10,
                                    modifier = Modifier.semantics {
                                        contentDescription = "${strings.settingsReaderFontSection}: $fontScaleLabel"
                                    }
                                )
                                Text(
                                    text = strings.settingsFontPreviewSample,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "“${strings.tagline}”",
                                    style = editorialSampleStyle,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    item(key = "privacy_section") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                            CuyaSectionHeader(title = strings.settingsPrivacySection)
                            Spacer(modifier = Modifier.height(CuyaSpacing.ExtraSmall))
                            PreferenceSwitchCard(
                                title = strings.settingsOnlineExplorerTitle,
                                subtitle = strings.settingsOnlineExplorerSubtitle,
                                checked = prefs.onlineExplorerEnabled,
                                onCheckedChange = onSetOnlineExplorerOptIn
                            )
                            PreferenceSwitchCard(
                                title = strings.settingsAiCompanionTitle,
                                subtitle = strings.settingsAiCompanionSubtitle,
                                checked = prefs.aiCompanionEnabled,
                                onCheckedChange = onSetAiCompanionOptIn
                            )
                        }
                    }

                    item(key = "data_controls") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                            OutlinedButton(
                                onClick = onResetPreferences,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = CuyaSpacing.MinTouchTarget),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text(
                                    text = strings.settingsResetPreferences,
                                    textAlign = TextAlign.Center
                                )
                            }
                            OutlinedButton(
                                onClick = onRequestWipe,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = CuyaSpacing.MinTouchTarget),
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text(
                                    text = strings.settingsDeletePrivateData,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreferenceSwitchCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = CuyaSpacing.MinTouchTarget)
                .toggleable(
                    value = checked,
                    role = Role.Switch,
                    onValueChange = onCheckedChange
                )
                .padding(CuyaSpacing.Default),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null
            )
        }
    }
}
