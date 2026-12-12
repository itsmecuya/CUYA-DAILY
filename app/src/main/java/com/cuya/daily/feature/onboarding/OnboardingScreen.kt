package com.cuya.daily.feature.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.ThemeMode
import com.cuya.daily.core.preferences.UserPreferences
import com.cuya.daily.core.ui.components.CuyaChoiceOptionCard
import com.cuya.daily.core.ui.components.CuyaOfflineBanner
import com.cuya.daily.core.ui.components.CuyaPrimaryActionButton
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing

@Composable
fun OnboardingScreen(
    preferences: UserPreferences,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onFinishOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    val totalSteps = 3

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = CuyaSpacing.Large, vertical = CuyaSpacing.Default)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(
                    onClick = onFinishOnboarding,
                    modifier = Modifier.heightIn(min = CuyaSpacing.MinTouchTarget)
                ) {
                    Text(text = strings.onboardingSkip)
                }
            }

            Spacer(modifier = Modifier.height(CuyaSpacing.Small))
            LinearProgressIndicator(
                progress = { (stepIndex + 1).toFloat() / totalSteps.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                strokeCap = StrokeCap.Round,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(CuyaSpacing.ExtraLarge))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Default)
            ) {
                when (stepIndex) {
                    0 -> OnboardingWelcomeStep()
                    1 -> OnboardingSetupStep(
                        selectedLanguage = preferences.language,
                        selectedTheme = preferences.themeMode,
                        onSelectLanguage = onSelectLanguage,
                        onSelectThemeMode = onSelectThemeMode
                    )
                    else -> OnboardingIntroStep()
                }
            }

            Spacer(modifier = Modifier.height(CuyaSpacing.Default))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
            ) {
                if (stepIndex > 0) {
                    OutlinedButton(
                        onClick = { stepIndex -= 1 },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = CuyaSpacing.MinTouchTarget),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(text = strings.onboardingBack)
                    }
                }

                CuyaPrimaryActionButton(
                    text = if (stepIndex < totalSteps - 1) {
                        strings.onboardingNext
                    } else {
                        strings.onboardingStartLearning
                    },
                    onClick = {
                        if (stepIndex < totalSteps - 1) {
                            stepIndex += 1
                        } else {
                            onFinishOnboarding()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun OnboardingWelcomeStep() {
    val strings = LocalAppStrings.current
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Icon(
            imageVector = Icons.Outlined.School,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .padding(CuyaSpacing.Medium)
                .size(32.dp)
        )
    }

    Text(
        text = strings.onboardingWelcomeTitle,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.semantics { heading() }
    )
    Text(
        text = strings.tagline,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
    Text(
        text = strings.onboardingWelcomeBody,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
            Text(
                text = strings.learningPrinciple,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(CuyaSpacing.ExtraSmall))
            Text(
                text = strings.developerCredit,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    CuyaOfflineBanner()
}

@Composable
private fun OnboardingSetupStep(
    selectedLanguage: AppLanguage,
    selectedTheme: ThemeMode,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit
) {
    val strings = LocalAppStrings.current

    Text(
        text = strings.onboardingSetupTitle,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.semantics { heading() }
    )
    Text(
        text = strings.onboardingSetupSubtitle,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Text(
        text = strings.onboardingLanguageLabel,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
        CuyaChoiceOptionCard(
            text = strings.languageIndonesian,
            selected = selectedLanguage == AppLanguage.INDONESIAN,
            onSelect = { onSelectLanguage(AppLanguage.INDONESIAN) }
        )
        CuyaChoiceOptionCard(
            text = strings.languageEnglish,
            selected = selectedLanguage == AppLanguage.ENGLISH,
            onSelect = { onSelectLanguage(AppLanguage.ENGLISH) }
        )
    }

    Spacer(modifier = Modifier.height(CuyaSpacing.Small))

    Text(
        text = strings.onboardingThemeLabel,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
        CuyaChoiceOptionCard(
            text = strings.themeSystem,
            selected = selectedTheme == ThemeMode.SYSTEM,
            onSelect = { onSelectThemeMode(ThemeMode.SYSTEM) }
        )
        CuyaChoiceOptionCard(
            text = strings.themeLight,
            selected = selectedTheme == ThemeMode.LIGHT,
            onSelect = { onSelectThemeMode(ThemeMode.LIGHT) }
        )
        CuyaChoiceOptionCard(
            text = strings.themeDark,
            selected = selectedTheme == ThemeMode.DARK,
            onSelect = { onSelectThemeMode(ThemeMode.DARK) }
        )
    }
}

@Composable
private fun OnboardingIntroStep() {
    val strings = LocalAppStrings.current

    Text(
        text = strings.onboardingIntroTitle,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.semantics { heading() }
    )

    OnboardingPillarCard(
        icon = Icons.Outlined.AutoStories,
        title = strings.onboardingPillarConceptTitle,
        body = strings.onboardingPillarConceptBody
    )
    OnboardingPillarCard(
        icon = Icons.Outlined.Quiz,
        title = strings.onboardingPillarQuizTitle,
        body = strings.onboardingPillarQuizBody
    )
    OnboardingPillarCard(
        icon = Icons.Outlined.Psychology,
        title = strings.onboardingPillarDecisionTitle,
        body = strings.onboardingPillarDecisionBody
    )
}

@Composable
private fun OnboardingPillarCard(
    icon: ImageVector,
    title: String,
    body: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(CuyaSpacing.Small)
                        .size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(CuyaSpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(CuyaSpacing.ExtraSmall))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
