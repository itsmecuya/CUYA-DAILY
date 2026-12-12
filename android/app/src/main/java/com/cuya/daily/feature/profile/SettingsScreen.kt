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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.preferences.UserPreferences
import com.cuya.daily.core.ui.components.CuyaChoiceOptionCard
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaSectionHeader
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing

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
                        onRetry = viewModel::retry
                    )
                }
            }

            is ProfileSettingsUiState.Success -> {
                if (state.isConfirmingWipe) {
                    AlertDialog(
                        onDismissRequest = viewModel::cancelWipePrivateData,
                        title = { Text(text = strings.settingsDeleteDialogTitle) },
                        text = { Text(text = strings.settingsDeleteDialogBody) },
                        confirmButton = {
                            TextButton(
                                onClick = viewModel::confirmWipePrivateData,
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
                                onClick = viewModel::cancelWipePrivateData,
                                enabled = !state.isProcessing
                            ) {
                                Text(text = strings.settingsDeleteDialogCancel)
                            }
                        }
                    )
                }

                val prefs = state.preferences
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Large)
                ) {
                    item(key = "language_section") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                            CuyaSectionHeader(title = strings.settingsLanguageSection)
                            Spacer(modifier = Modifier.height(CuyaSpacing.ExtraSmall))
                            CuyaChoiceOptionCard(
                                text = strings.languageIndonesian,
                                selected = prefs.language == AppLanguage.INDONESIAN,
                                onSelect = { viewModel.setLanguage(AppLanguage.INDONESIAN) }
                            )
                            CuyaChoiceOptionCard(
                                text = strings.languageEnglish,
                                selected = prefs.language == AppLanguage.ENGLISH,
                                onSelect = { viewModel.setLanguage(AppLanguage.ENGLISH) }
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
                                onSelect = { viewModel.setThemeMode(ThemeMode.SYSTEM) }
                            )
                            CuyaChoiceOptionCard(
                                text = strings.themeLight,
                                selected = prefs.themeMode == ThemeMode.LIGHT,
                                onSelect = { viewModel.setThemeMode(ThemeMode.LIGHT) }
                            )
                            CuyaChoiceOptionCard(
                                text = strings.themeDark,
                                selected = prefs.themeMode == ThemeMode.DARK,
                                onSelect = { viewModel.setThemeMode(ThemeMode.DARK) }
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
                                Slider(
                                    value = prefs.readerFontScale,
                                    onValueChange = viewModel::setReaderFontScale,
                                    valueRange = UserPreferences.MIN_FONT_SCALE..UserPreferences.MAX_FONT_SCALE,
                                    steps = 10
                                )
                                Text(
                                    text = strings.settingsFontPreviewSample,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                onCheckedChange = viewModel::setOnlineExplorerOptIn
                            )
                            PreferenceSwitchCard(
                                title = strings.settingsAiCompanionTitle,
                                subtitle = strings.settingsAiCompanionSubtitle,
                                checked = prefs.aiCompanionEnabled,
                                onCheckedChange = viewModel::setAiCompanionOptIn
                            )
                        }
                    }

                    item(key = "data_controls") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                            OutlinedButton(
                                onClick = viewModel::resetPreferencesToDefault,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = CuyaSpacing.MinTouchTarget),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text(text = strings.settingsResetPreferences)
                            }
                            OutlinedButton(
                                onClick = viewModel::requestWipePrivateData,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = CuyaSpacing.MinTouchTarget),
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text(text = strings.settingsDeletePrivateData)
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
                onCheckedChange = onCheckedChange
            )
        }
    }
}
