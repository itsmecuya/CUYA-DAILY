package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AdaptiveReviewSessionSpec
import com.example.domain.assessTopicMastery
import com.example.i18n.fmt1
import com.example.model.AppLanguage
import com.example.model.LessonStage
import com.example.model.MasteryStage
import com.example.model.ReviewConfidence
import com.example.model.TopicReviewState
import com.example.ui.CuyaUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.categoryVisualPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReviewSessionScreen(
    lessonId: String,
    spec: AdaptiveReviewSessionSpec?,
    state: CuyaUiState,
    onBack: () -> Unit,
    onOpenLesson: (String, LessonStage) -> Unit,
    onSubmitReview: (
        lessonId: String,
        recallConfirmed: Boolean,
        misconceptionPassed: Boolean,
        scenarioPassed: Boolean,
        conceptRecallNote: String,
        confidence: ReviewConfidence,
    ) -> TopicReviewState,
) {
    BackHandler { onBack() }

    val exp = state.exp
    val strings = state.strings
    val extra = LocalCuyaColors.current
    val isId = state.preferences.language == AppLanguage.ID

    if (spec == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.backCd)
                }
                Text(exp.reviewSessionTitle, style = MaterialTheme.typography.titleLarge)
            }
            EmptyStateCard(
                icon = Icons.Outlined.Psychology,
                title = strings.emptySearchTitle,
                subtitle = strings.emptySearchSubtitle,
                actionLabel = strings.backCd,
                onAction = onBack,
            )
        }
        return
    }

    val palette = categoryVisualPalette(spec.categoryId, extra.isDark)

    // Saveable review step state so rotation / config changes never drop answers
    var stepIndex by rememberSaveable(lessonId) { mutableIntStateOf(0) } // 0..3 interactive, 4 = summary
    var recallNote by rememberSaveable(lessonId) { mutableStateOf("") }
    var recallRevealed by rememberSaveable(lessonId) { mutableStateOf(false) }
    var recallChoiceRecorded by rememberSaveable(lessonId) { mutableStateOf<Boolean?>(null) }

    var selectedMisconceptionIdx by rememberSaveable(lessonId) { mutableIntStateOf(-1) }
    var misconceptionChecked by rememberSaveable(lessonId) { mutableStateOf(false) }

    var selectedScenarioIdx by rememberSaveable(lessonId) { mutableIntStateOf(-1) }
    var scenarioOpenNote by rememberSaveable(lessonId) { mutableStateOf("") }
    var scenarioRevealed by rememberSaveable(lessonId) { mutableStateOf(false) }
    var scenarioAppliedPass by rememberSaveable(lessonId) { mutableStateOf<Boolean?>(null) }

    var selectedConfidenceName by rememberSaveable(lessonId) { mutableStateOf<String?>(null) }

    var savedScorePercent by rememberSaveable(lessonId) { mutableIntStateOf(-1) }
    var savedIntervalDays by rememberSaveable(lessonId) { mutableIntStateOf(0) }
    var savedDueEpochMs by rememberSaveable(lessonId) { mutableStateOf(0L) }

    val selectedConfidence = selectedConfidenceName?.let { name ->
        ReviewConfidence.entries.firstOrNull { it.name == name }
    }

    val stepBadge = when (stepIndex) {
        0 -> exp.reviewStepRetrievalBadge
        1 -> exp.reviewStepMisconceptionBadge
        2 -> exp.reviewStepScenarioBadge
        3 -> exp.reviewStepConfidenceBadge
        else -> exp.reviewSummaryTitle
    }

    val dateFormatter = remember(state.preferences.language) {
        val locale = if (isId) Locale.forLanguageTag("id-ID") else Locale.US
        SimpleDateFormat("EEE, d MMM yyyy", locale)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("review_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.backCd)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exp.reviewSessionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${spec.categoryTitle} • ${spec.lessonTitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(shape = CircleShape, color = palette.container) {
                Text(
                    text = stepBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        LinearProgressIndicator(
            progress = { ((stepIndex.coerceIn(0, 4) + 1) / 5f).coerceIn(0.2f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = palette.accent,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )

        when (stepIndex) {
            // STEP 1: Active Retrieval Practice & Concept Recall
            0 -> {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = exp.reviewRetrievalTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = spec.retrievalPrompt,
                            fontFamily = LoraFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extra.surfaceTinted,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = spec.objectiveCue,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                        OutlinedTextField(
                            value = recallNote,
                            onValueChange = { recallNote = it },
                            placeholder = {
                                Text(exp.reviewRetrievalInputPlaceholder, style = MaterialTheme.typography.bodySmall)
                            },
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("review_recall_input"),
                        )
                        if (!recallRevealed) {
                            Button(
                                onClick = { recallRevealed = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("review_reveal_recall_button"),
                            ) {
                                Text(exp.reviewRetrievalRevealAction)
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.container.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = exp.reviewRetrievalTakeawaysHeader.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.accent,
                                    )
                                    spec.keyTakeaways.forEach { bullet ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("•", color = palette.accent, fontWeight = FontWeight.Bold)
                                            Text(bullet, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                    if (spec.whyItMatters.isNotBlank()) {
                                        Text(
                                            text = spec.whyItMatters,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (!spec.priorReflectionNote.isNullOrBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(
                                                    text = exp.reviewRetrievalPriorReflectionHeader.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = "“${spec.priorReflectionNote}”",
                                                    fontFamily = LoraFontFamily,
                                                    fontStyle = FontStyle.Italic,
                                                    fontSize = 13.sp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Text(
                                text = exp.reviewRetrievalConfirmPrompt,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            SelfCheckChoiceCard(
                                label = exp.reviewRetrievalPassOption,
                                selected = recallChoiceRecorded == true,
                                isPositive = true,
                                onClick = { recallChoiceRecorded = true },
                                modifier = Modifier.testTag("review_recall_pass_button"),
                            )
                            SelfCheckChoiceCard(
                                label = exp.reviewRetrievalMissOption,
                                selected = recallChoiceRecorded == false,
                                isPositive = false,
                                onClick = { recallChoiceRecorded = false },
                                modifier = Modifier.testTag("review_recall_miss_button"),
                            )

                            Button(
                                enabled = recallChoiceRecorded != null,
                                onClick = { stepIndex = 1 },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("review_step_next_button"),
                            ) {
                                Text(exp.reviewNextStepAction)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // STEP 2: Misconception Check
            1 -> {
                val mc = spec.misconceptionCheck
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = exp.reviewMisconceptionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = mc.prompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        mc.options.forEachIndexed { idx, option ->
                            val isSelected = selectedMisconceptionIdx == idx
                            val isCorrectOption = idx == mc.correctIndex
                            val borderColor = when {
                                misconceptionChecked && isCorrectOption -> MaterialTheme.colorScheme.secondary
                                misconceptionChecked && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            val bgColor = when {
                                misconceptionChecked && isCorrectOption -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                                misconceptionChecked && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                else -> extra.surfaceTinted
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                border = BorderStroke(if (isSelected || (misconceptionChecked && isCorrectOption)) 1.5.dp else 1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable(enabled = !misconceptionChecked) { selectedMisconceptionIdx = idx }
                                    .testTag("review_misconception_opt_$idx"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    if (misconceptionChecked && isCorrectOption) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                    } else if (misconceptionChecked && isSelected) {
                                        Icon(Icons.Rounded.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                    Text(
                                        text = option.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        if (!misconceptionChecked) {
                            Button(
                                enabled = selectedMisconceptionIdx >= 0,
                                onClick = { misconceptionChecked = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("review_check_misconception_button"),
                            ) {
                                Text(exp.reviewMisconceptionCheckAction)
                            }
                        } else {
                            val passed = selectedMisconceptionIdx == mc.correctIndex
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (passed) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = if (passed) exp.reviewMisconceptionCorrectLabel else exp.reviewMisconceptionTrapLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (passed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
                                    )
                                    Text(
                                        text = mc.rationale,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (mc.misconceptionNote.isNotBlank()) {
                                        Text(
                                            text = "${exp.reviewMisconceptionPitfallPrefix} ${mc.misconceptionNote}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            Button(
                                onClick = { stepIndex = 2 },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("review_step_next_button"),
                            ) {
                                Text(exp.reviewNextStepAction)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // STEP 3: Scenario Transfer & Application
            2 -> {
                val sc = spec.scenarioTransfer
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = exp.reviewScenarioTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extra.surfaceTinted,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(sc.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text(sc.context, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                Text(sc.prompt, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        if (sc.options.isNotEmpty()) {
                            sc.options.forEachIndexed { idx, opt ->
                                val selected = selectedScenarioIdx == idx
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        if (selected) 1.5.dp else 1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable { selectedScenarioIdx = idx }
                                        .testTag("review_scenario_opt_$idx"),
                                ) {
                                    Text(
                                        text = opt.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(14.dp),
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = exp.reviewScenarioOpenPromptHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedTextField(
                                value = scenarioOpenNote,
                                onValueChange = { scenarioOpenNote = it },
                                placeholder = { Text(exp.reviewScenarioOpenPlaceholder, style = MaterialTheme.typography.bodySmall) },
                                minLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("review_scenario_input"),
                            )
                        }

                        val canRevealScenario = if (sc.options.isNotEmpty()) {
                            selectedScenarioIdx >= 0
                        } else {
                            scenarioOpenNote.trim().length >= 3
                        }

                        if (!scenarioRevealed) {
                            Button(
                                enabled = canRevealScenario,
                                onClick = { scenarioRevealed = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("review_reveal_scenario_button"),
                            ) {
                                Text(exp.reviewScenarioRevealAction)
                            }
                        } else {
                            val selectedOpt = sc.options.getOrNull(selectedScenarioIdx)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.container.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                                        Text(exp.reviewScenarioInsightHeader.uppercase(), style = MaterialTheme.typography.labelSmall, color = palette.accent)
                                    }
                                    if (selectedOpt != null && selectedOpt.feedback.isNotBlank() && selectedOpt.feedback != sc.idealInsight) {
                                        Text(selectedOpt.feedback, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                    if (!selectedOpt?.tradeOffNote.isNullOrBlank()) {
                                        Text(
                                            text = "“${selectedOpt?.tradeOffNote}”",
                                            fontFamily = LoraFontFamily,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = sc.idealInsight,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }

                            Text(
                                text = exp.reviewScenarioConfirmPrompt,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            SelfCheckChoiceCard(
                                label = exp.reviewScenarioAppliedPass,
                                selected = scenarioAppliedPass == true,
                                isPositive = true,
                                onClick = { scenarioAppliedPass = true },
                                modifier = Modifier.testTag("review_scenario_pass_button"),
                            )
                            SelfCheckChoiceCard(
                                label = exp.reviewScenarioAppliedNeedExample,
                                selected = scenarioAppliedPass == false,
                                isPositive = false,
                                onClick = { scenarioAppliedPass = false },
                                modifier = Modifier.testTag("review_scenario_miss_button"),
                            )

                            Button(
                                enabled = scenarioAppliedPass != null,
                                onClick = { stepIndex = 3 },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("review_step_next_button"),
                            ) {
                                Text(exp.reviewNextStepAction)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // STEP 4: Confidence Reflection & Scheduling
            3 -> {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = exp.reviewConfidenceTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = exp.reviewConfidenceSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        val confidenceOptions = listOf(
                            Triple(ReviewConfidence.UNSURE, exp.reviewConfidenceUnsure, exp.reviewConfidenceUnsureHint),
                            Triple(ReviewConfidence.STEADY, exp.reviewConfidenceSteady, exp.reviewConfidenceSteadyHint),
                            Triple(ReviewConfidence.CONFIDENT, exp.reviewConfidenceConfident, exp.reviewConfidenceConfidentHint),
                        )

                        confidenceOptions.forEach { (conf, title, hint) ->
                            val selected = selectedConfidence == conf
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else extra.surfaceTinted,
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .clickable { selectedConfidenceName = conf.name }
                                    .testTag("review_confidence_${conf.name.lowercase()}"),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        Button(
                            enabled = selectedConfidence != null,
                            onClick = {
                                val conf = selectedConfidence ?: return@Button
                                val recallOk = recallChoiceRecorded == true
                                val misconceptionOk = selectedMisconceptionIdx == spec.misconceptionCheck.correctIndex
                                val scenarioOk = scenarioAppliedPass == true
                                val combinedNote = listOf(recallNote.trim(), scenarioOpenNote.trim())
                                    .filter { it.isNotEmpty() }
                                    .joinToString(" | ")
                                val saved = onSubmitReview(
                                    lessonId,
                                    recallOk,
                                    misconceptionOk,
                                    scenarioOk,
                                    combinedNote,
                                    conf,
                                )
                                savedScorePercent = saved.lastScorePercent
                                savedIntervalDays = saved.intervalDays
                                savedDueEpochMs = saved.nextReviewDueAtEpochMs
                                stepIndex = 4
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("review_submit_button"),
                        ) {
                            Text(exp.reviewFinishAction)
                        }
                    }
                }
            }

            // SUMMARY: Schedule, Next Due Date, Mastery Stage
            else -> {
                val lessonSummary = state.lessons.firstOrNull { it.id == lessonId }
                val latestState = state.activity.reviewStates[lessonId]
                val progressRec = state.activity.progress[lessonId]
                val hasGrowthLog = state.preferences.growthActionLogs.any { it.lessonId == lessonId }
                val mastery = if (lessonSummary != null) {
                    assessTopicMastery(lessonSummary, progressRec, latestState, hasGrowthLog)
                } else {
                    MasteryStage.LEARNING
                }
                val masteryLabel = when (mastery) {
                    MasteryStage.NOT_STARTED -> exp.progressStageCompletionLabel
                    MasteryStage.LEARNING -> exp.progressStageCompletionLabel
                    MasteryStage.RETAINED -> exp.progressStageRetainedLabel
                    MasteryStage.MASTERED -> exp.progressStageMasteredLabel
                }
                val formattedNextDate = if (savedDueEpochMs > 0L) dateFormatter.format(Date(savedDueEpochMs)) else "—"

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Column {
                                Text(exp.reviewSummaryTitle, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                                Text(spec.lessonTitle, style = MaterialTheme.typography.labelMedium, color = palette.accent)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = extra.surfaceTinted,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = fmt1(exp.reviewSummaryScoreFormat, savedScorePercent.coerceAtLeast(0)),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = fmt1(exp.reviewSummaryIntervalFormat, savedIntervalDays),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Text(
                                    text = fmt1(exp.reviewSummaryNextDueFormat, formattedNextDate),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Text(
                                        text = masteryLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }

                        Text(
                            text = exp.reviewSummaryRuleNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Button(
                            onClick = onBack,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("review_done_button"),
                        ) {
                            Text(exp.reviewSummaryDoneAction)
                        }

                        OutlinedButton(
                            onClick = { onOpenLesson(lessonId, LessonStage.LEARN) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Text(exp.reviewSummaryOpenLessonAction)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SelfCheckChoiceCard(
    label: String,
    selected: Boolean,
    isPositive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeColor = if (isPositive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
    val containerColor = if (selected) {
        if (isPositive) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) activeColor else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (isPositive) Icons.Rounded.CheckCircle else Icons.Outlined.Psychology,
                contentDescription = null,
                tint = if (selected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
