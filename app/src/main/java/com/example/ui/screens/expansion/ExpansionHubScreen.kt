package com.example.ui.screens.expansion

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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.architecture.ExpansionModuleRegistry
import com.example.core.contracts.FeatureConfigEntry
import com.example.connectivity.ConnectivityState
import com.example.expansion.ExpansionLabCategory
import com.example.expansion.ExpansionLabId
import com.example.model.AppLanguage
import com.example.runtime.ProgressiveFeatureGate
import com.example.ui.CuyaUiState
import com.example.ui.components.DomainMotifBadge
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.pillarVisualPalette

@Composable
fun ExpansionHubScreen(
    state: CuyaUiState,
    registry: ExpansionModuleRegistry,
    remoteConfigs: List<FeatureConfigEntry>,
    connectivity: ConnectivityState,
    onBack: () -> Unit,
    onOpenLab: (ExpansionLabId) -> Unit,
) {
    BackHandler { onBack() }

    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    val extra = LocalCuyaColors.current

    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("ALL") }

    val categoryOptions = remember(isId) {
        listOf("ALL" to (if (isId) "Semua (38)" else "All (38)")) +
            ExpansionLabCategory.entries.map { cat ->
                cat.name to (if (isId) cat.titleId else cat.titleEn)
            }
    }

    val filteredLabs = remember(query, selectedCategory, lang) {
        val q = query.trim().lowercase()
        ExpansionLabId.entries.filter { lab ->
            val catMatch = selectedCategory == "ALL" || lab.category.name == selectedCategory
            if (!catMatch) return@filter false
            if (q.isEmpty()) return@filter true
            lab.title(lang).lowercase().contains(q) ||
                lab.subtitle(lang).lowercase().contains(q) ||
                lab.numberLabel.contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        LabScaffoldHeader(
            title = if (isId) "Studio & Lab Ekspansi CUYA" else "CUYA Expansion Studios & Labs",
            subtitle = if (isId) "38 kapabilitas cerdas offline-first, terhubung, & siap Rp0" else "38 connected offline-first intelligence & growth studios",
            backCd = state.strings.backCd,
            badgeLabel = "${ExpansionLabId.entries.size} Labs",
            onBack = onBack,
        )

        // Hero Quick Cockpit Summary
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(extra.heroBrush),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isId) "Gelombang Ekspansi 1 • Discover. Think. Decide. Do. Grow." else "Expansion Wave 1 • Discover. Think. Decide. Do. Grow.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroStatPill(
                        value = "${state.activity.vaultNotes.size}",
                        label = if (isId) "Catatan Vault" else "Vault Notes",
                        modifier = Modifier.weight(1f),
                    )
                    HeroStatPill(
                        value = "${state.activity.storedProjects.size}",
                        label = if (isId) "Proyek" else "Projects",
                        modifier = Modifier.weight(1f),
                    )
                    HeroStatPill(
                        value = state.calibrationSummary.brierScore?.toString() ?: "—",
                        label = "Brier",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickHubShortcut(
                        label = if (isId) "Simulator 9 Domain" else "9-Domain Sim",
                        onClick = { onOpenLab(ExpansionLabId.LIFE_SIMULATOR) },
                        modifier = Modifier.weight(1f),
                    )
                    QuickHubShortcut(
                        label = if (isId) "Jurnal Kalibrasi" else "Calibration",
                        onClick = { onOpenLab(ExpansionLabId.DECISION_CALIBRATION_JOURNAL) },
                        modifier = Modifier.weight(1f),
                    )
                    QuickHubShortcut(
                        label = if (isId) "Dasbor Hidup" else "Life Cockpit",
                        onClick = { onOpenLab(ExpansionLabId.PERSONAL_LIFE_DASHBOARD) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(if (isId) "Cari lab, simulator, vault, kalibrasi..." else "Search labs, simulator, vault, calibration...") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = state.strings.learnClearSearchCd)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("expansion_hub_search"),
        )

        LabPillRow(
            items = categoryOptions,
            selectedKey = selectedCategory,
            onSelect = { selectedCategory = it },
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (filteredLabs.isEmpty()) {
                StudioEmptyStateCard(
                    title = if (isId) "Tidak Ada Studio yang Cocok" else "No Matching Studios",
                    subtitle = if (isId) {
                        "Tidak ditemukan studio untuk '$query'. Atur ulang filter untuk melihat seluruh 38 Studio CUYA."
                    } else {
                        "No studio matches '$query'. Reset filters to browse all 38 CUYA Expansion Studios."
                    },
                    actionLabel = if (isId) "Atur Ulang Filter" else "Reset Filters",
                    onAction = {
                        query = ""
                        selectedCategory = "ALL"
                    },
                )
            }
            filteredLabs.forEach { lab ->
                val palette = pillarVisualPalette(lab.pillar, extra.isDark)
                val descriptor = registry.find(lab.moduleId)
                val userDisabled = lab.moduleId in state.preferences.disabledModuleIds
                val gateDecision = descriptor?.let {
                    ProgressiveFeatureGate.evaluate(
                        module = it,
                        appVersionCode = 1,
                        remoteConfigs = remoteConfigs,
                        connectivity = connectivity,
                        consentLedger = state.consentLedger,
                        grantedConsentScope = if (lab.requiresConsent) com.example.identity.ConsentScope.REMOTE_CONTENT_UPDATES else null,
                    )
                }
                val isReady = !userDisabled && (gateDecision?.isAvailable ?: true)

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp)
                        .clickable { onOpenLab(lab) }
                        .testTag("lab_card_${lab.name.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DomainMotifBadge(
                                categoryId = lab.domainId,
                                modifier = Modifier.size(38.dp),
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.container,
                                modifier = Modifier.size(width = 36.dp, height = 38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = lab.numberLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.onContainer,
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = lab.title(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = if (isReady) palette.container.copy(alpha = 0.7f) else MaterialTheme.colorScheme.tertiaryContainer,
                                ) {
                                    Text(
                                        text = when {
                                            userDisabled -> if (isId) "Dijeda" else "Paused"
                                            lab.requiresConsent && !isReady -> if (isId) "Butuh Izin" else "Consent"
                                            else -> pillarDisplayName(lab.pillar, lang)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isReady) palette.onContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = lab.subtitle(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = lab.title(lang),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun HeroStatPill(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}

@Composable
private fun QuickHubShortcut(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.22f),
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
