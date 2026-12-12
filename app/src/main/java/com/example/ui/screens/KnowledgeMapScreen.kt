package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Science
import com.example.domain.KnowledgeGraphModel
import com.example.domain.KnowledgeGraphNode
import com.example.domain.RelationshipType
import com.example.domain.ResolvedTopicConnection
import com.example.domain.TopicNodeStatus
import com.example.domain.ValidatedTopicConnection
import com.example.domain.connectionsForLesson
import com.example.domain.experimentsForLesson
import com.example.domain.scenariosForLesson
import com.example.i18n.ExperienceStrings
import com.example.i18n.fmt1
import com.example.i18n.fmt3
import com.example.i18n.relationshipTypeLabel
import com.example.i18n.topicNodeStatusLabel
import com.example.model.AppLanguage
import com.example.model.LessonStage
import com.example.ui.CuyaUiState
import com.example.ui.components.CategoryVisualEmblem
import com.example.ui.components.CuyaSectionHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.categoryVisualPalette
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class NormalizedNodeLayout(
    val node: KnowledgeGraphNode,
    val nx: Float,
    val ny: Float,
)

@Composable
fun KnowledgeMapScreen(
    state: CuyaUiState,
    initialFocusLessonId: String? = null,
    initialDomainFilter: String? = null,
    onBack: () -> Unit,
    onOpenLesson: (String, LessonStage) -> Unit,
    onOpenReview: (String) -> Unit,
    onOpenDecisionSimulator: (String?, String?) -> Unit = { _, _ -> },
    onOpenActionHistory: (String?, String?) -> Unit = { _, _ -> },
) {
    BackHandler { onBack() }

    val graph = state.knowledgeGraph
    val exp = state.exp
    val strings = state.strings

    var domainFilter by rememberSaveable(initialDomainFilter) { mutableStateOf(initialDomainFilter) }
    var subgraphFocused by rememberSaveable(initialFocusLessonId) {
        mutableStateOf(initialFocusLessonId != null)
    }
    var selectedLessonId by rememberSaveable(initialFocusLessonId) {
        mutableStateOf(
            initialFocusLessonId?.takeIf { graph.nodesById.containsKey(it) }
                ?: graph.nodes.firstOrNull { it.hasAnyActivity }?.lesson?.id
                ?: graph.nodes.firstOrNull()?.lesson?.id
        )
    }

    val visibleNodes = remember(graph, domainFilter, selectedLessonId, subgraphFocused) {
        when {
            subgraphFocused && selectedLessonId != null -> {
                val neighborIds = connectionsForLesson(graph, selectedLessonId!!).map { it.relatedLesson.id }.toSet()
                graph.nodes.filter { it.lesson.id == selectedLessonId || it.lesson.id in neighborIds }
            }
            domainFilter != null -> {
                val filteredIds = graph.nodes.filter { it.lesson.categoryId == domainFilter }.map { it.lesson.id }.toSet()
                val bridgeNeighbors = graph.connections.flatMap { conn ->
                    when {
                        conn.sourceTopicId in filteredIds -> listOf(conn.targetTopicId)
                        conn.targetTopicId in filteredIds -> listOf(conn.sourceTopicId)
                        else -> emptyList()
                    }
                }.toSet()
                graph.nodes.filter { it.lesson.id in filteredIds || it.lesson.id in bridgeNeighbors }
            }
            else -> graph.nodes
        }
    }

    val effectiveSelectedNode = remember(graph, visibleNodes, selectedLessonId) {
        graph.nodesById[selectedLessonId]?.takeIf { n -> visibleNodes.any { it.lesson.id == n.lesson.id } }
            ?: visibleNodes.firstOrNull()
    }

    val selectedConnections = remember(graph, effectiveSelectedNode, domainFilter) {
        val node = effectiveSelectedNode ?: return@remember emptyList()
        val allForTopic = connectionsForLesson(graph, node.lesson.id)
        if (domainFilter == null || subgraphFocused) {
            allForTopic
        } else {
            allForTopic.filter {
                it.connection.sourceCategoryId == domainFilter || it.connection.targetCategoryId == domainFilter
            }
        }
    }

    val visibleNodeIds = remember(visibleNodes) { visibleNodes.map { it.lesson.id }.toSet() }
    val visibleEdges = remember(graph, visibleNodeIds, subgraphFocused, effectiveSelectedNode) {
        graph.connections.filter { conn ->
            if (conn.sourceTopicId !in visibleNodeIds || conn.targetTopicId !in visibleNodeIds) return@filter false
            if (subgraphFocused && effectiveSelectedNode != null) {
                conn.sourceTopicId == effectiveSelectedNode.lesson.id || conn.targetTopicId == effectiveSelectedNode.lesson.id
            } else {
                true
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 720.dp
        val isMedium = maxWidth >= 600.dp
        val horizontalPadding = if (isMedium) 20.dp else 16.dp

        if (isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPadding, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                KnowledgeMapTopBar(
                    title = exp.crossDomain.knowledgeMapTitle,
                    subtitle = exp.crossDomain.knowledgeMapSubtitle,
                    backCd = strings.backCd,
                    onBack = onBack,
                )

                KnowledgeMapSummaryStrip(graph = graph, exp = exp)

                KnowledgeMapControlsRow(
                    state = state,
                    domainFilter = domainFilter,
                    subgraphFocused = subgraphFocused,
                    canUseSubgraph = effectiveSelectedNode != null,
                    onSelectDomain = { next ->
                        domainFilter = next
                        if (next != null && effectiveSelectedNode?.lesson?.categoryId != next) {
                            selectedLessonId = graph.nodes.firstOrNull { it.lesson.categoryId == next }?.lesson?.id
                        }
                    },
                    onToggleSubgraph = { subgraphFocused = it },
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.12f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        InteractiveKnowledgeCanvasCard(
                            graph = graph,
                            visibleNodes = visibleNodes,
                            visibleEdges = visibleEdges,
                            selectedNode = effectiveSelectedNode,
                            subgraphFocused = subgraphFocused,
                            exp = exp,
                            onSelectNode = { selectedLessonId = it },
                            canvasHeightDp = 340,
                        )
                        KnowledgeMapLegendCard(exp = exp)
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.88f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        TopicInspectorPanel(
                            selectedNode = effectiveSelectedNode,
                            connections = selectedConnections,
                            subgraphFocused = subgraphFocused,
                            language = state.preferences.language,
                            exp = exp,
                            onToggleSubgraph = { subgraphFocused = !subgraphFocused },
                            onSelectNode = { selectedLessonId = it },
                            onOpenLesson = onOpenLesson,
                            onOpenReview = onOpenReview,
                            onOpenDecisionSimulator = onOpenDecisionSimulator,
                            onOpenActionHistory = onOpenActionHistory,
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPadding, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                KnowledgeMapTopBar(
                    title = exp.crossDomain.knowledgeMapTitle,
                    subtitle = exp.crossDomain.knowledgeMapSubtitle,
                    backCd = strings.backCd,
                    onBack = onBack,
                )

                KnowledgeMapSummaryStrip(graph = graph, exp = exp)

                KnowledgeMapControlsRow(
                    state = state,
                    domainFilter = domainFilter,
                    subgraphFocused = subgraphFocused,
                    canUseSubgraph = effectiveSelectedNode != null,
                    onSelectDomain = { next ->
                        domainFilter = next
                        if (next != null && effectiveSelectedNode?.lesson?.categoryId != next) {
                            selectedLessonId = graph.nodes.firstOrNull { it.lesson.categoryId == next }?.lesson?.id
                        }
                    },
                    onToggleSubgraph = { subgraphFocused = it },
                )

                InteractiveKnowledgeCanvasCard(
                    graph = graph,
                    visibleNodes = visibleNodes,
                    visibleEdges = visibleEdges,
                    selectedNode = effectiveSelectedNode,
                    subgraphFocused = subgraphFocused,
                    exp = exp,
                    onSelectNode = { selectedLessonId = it },
                    canvasHeightDp = if (isMedium) 310 else 270,
                )

                TopicInspectorPanel(
                    selectedNode = effectiveSelectedNode,
                    connections = selectedConnections,
                    subgraphFocused = subgraphFocused,
                    language = state.preferences.language,
                    exp = exp,
                    onToggleSubgraph = { subgraphFocused = !subgraphFocused },
                    onSelectNode = { selectedLessonId = it },
                    onOpenLesson = onOpenLesson,
                    onOpenReview = onOpenReview,
                    onOpenDecisionSimulator = onOpenDecisionSimulator,
                    onOpenActionHistory = onOpenActionHistory,
                )

                KnowledgeMapLegendCard(exp = exp)

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun KnowledgeMapTopBar(
    title: String,
    subtitle: String,
    backCd: String,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("knowledge_map_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = backCd,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun KnowledgeMapSummaryStrip(
    graph: KnowledgeGraphModel,
    exp: ExperienceStrings,
) {
    val extra = LocalCuyaColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = extra.surfaceTinted,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("knowledge_map_summary_strip"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Hub,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = fmt3(
                        exp.crossDomain.knowledgeMapStructureBannerFormat,
                        graph.totalTopicsCount,
                        graph.totalConnectionsCount,
                        graph.crossDomainConnectionCount,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = fmt3(
                    exp.crossDomain.knowledgeMapPersonalBannerFormat,
                    graph.activeDomainCount,
                    graph.domainClusters.size.coerceAtLeast(6),
                    graph.exploredCrossDomainBridgesCount,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            if (!graph.hasAnyPersonalActivity) {
                Text(
                    text = exp.crossDomain.knowledgeMapEmptyPersonalNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun KnowledgeMapControlsRow(
    state: CuyaUiState,
    domainFilter: String?,
    subgraphFocused: Boolean,
    canUseSubgraph: Boolean,
    onSelectDomain: (String?) -> Unit,
    onToggleSubgraph: (Boolean) -> Unit,
) {
    val exp = state.exp
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChipPill(
                label = exp.crossDomain.knowledgeMapOverviewMode,
                selected = !subgraphFocused,
                onClick = { onToggleSubgraph(false) },
            )
            if (canUseSubgraph) {
                FilterChipPill(
                    label = exp.crossDomain.knowledgeMapSubgraphMode,
                    selected = subgraphFocused,
                    onClick = { onToggleSubgraph(true) },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChipPill(
                label = exp.crossDomain.knowledgeMapAllDomainsFilter,
                selected = domainFilter == null,
                onClick = { onSelectDomain(null) },
            )
            state.categories.forEach { cat ->
                val selected = domainFilter == cat.id
                FilterChipPill(
                    label = cat.title,
                    selected = selected,
                    onClick = { onSelectDomain(if (selected) null else cat.id) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractiveKnowledgeCanvasCard(
    graph: KnowledgeGraphModel,
    visibleNodes: List<KnowledgeGraphNode>,
    visibleEdges: List<ValidatedTopicConnection>,
    selectedNode: KnowledgeGraphNode?,
    subgraphFocused: Boolean,
    exp: ExperienceStrings,
    onSelectNode: (String) -> Unit,
    canvasHeightDp: Int,
) {
    val extra = LocalCuyaColors.current
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface

    if (visibleNodes.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Outlined.Hub,
            title = exp.crossDomain.knowledgeMapTitle,
            subtitle = exp.crossDomain.knowledgeMapNoConnectionsForTopic,
        )
        return
    }

    val normalizedLayouts = remember(visibleNodes, visibleEdges, selectedNode?.lesson?.id, subgraphFocused, graph.domainClusters) {
        computeNormalizedGraphLayout(
            visibleNodes = visibleNodes,
            visibleEdges = visibleEdges,
            focusNodeId = selectedNode?.lesson?.id,
            subgraphFocused = subgraphFocused,
            domainOrder = graph.domainClusters.map { it.category.id },
        )
    }

    val nodeColorMap = remember(visibleNodes, extra.isDark) {
        visibleNodes.associate { node ->
            node.lesson.id to categoryVisualPalette(node.lesson.categoryId, extra.isDark).accent
        }
    }
    val statusColorMap = remember(visibleNodes, extra.isDark, primaryColor, outlineColor, extra.success) {
        visibleNodes.associate { node ->
            node.lesson.id to statusAccentColor(node.status, extra.isDark, primaryColor, extra.success, outlineColor)
        }
    }

    val semanticMapSummary = fmt3(
        exp.crossDomain.knowledgeMapStructureBannerFormat,
        visibleNodes.size,
        visibleEdges.size,
        visibleEdges.count { it.isCrossDomain },
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("knowledge_map_canvas_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(canvasHeightDp.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(extra.surfaceTinted)
                    .semantics { contentDescription = semanticMapSummary }
                    .pointerInput(normalizedLayouts) {
                        detectTapGestures { tapOffset ->
                            val w = size.width.toFloat()
                            val h = size.height.toFloat()
                            if (w <= 0f || h <= 0f) return@detectTapGestures
                            val padX = w * 0.11f
                            val padY = h * 0.13f
                            val usableW = (w - padX * 2f).coerceAtLeast(1f)
                            val usableH = (h - padY * 2f).coerceAtLeast(1f)
                            val hitThreshold = 34.dp.toPx()

                            var closestId: String? = null
                            var bestDist = Float.MAX_VALUE
                            normalizedLayouts.forEach { item ->
                                val px = padX + item.nx * usableW
                                val py = padY + item.ny * usableH
                                val d = hypot(tapOffset.x - px, tapOffset.y - py)
                                if (d <= hitThreshold && d < bestDist) {
                                    bestDist = d
                                    closestId = item.node.lesson.id
                                }
                            }
                            closestId?.let(onSelectNode)
                        }
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val padX = size.width * 0.11f
                    val padY = size.height * 0.13f
                    val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                    val usableH = (size.height - padY * 2f).coerceAtLeast(1f)

                    val posById = normalizedLayouts.associate { item ->
                        item.node.lesson.id to Offset(
                            x = padX + item.nx * usableW,
                            y = padY + item.ny * usableH,
                        )
                    }

                    val selectedId = selectedNode?.lesson?.id

                    // Draw inactive background edges softly first, then highlighted edges on top
                    visibleEdges.forEach { conn ->
                        val start = posById[conn.sourceTopicId] ?: return@forEach
                        val end = posById[conn.targetTopicId] ?: return@forEach
                        val touchesSelected = selectedId != null &&
                            (conn.sourceTopicId == selectedId || conn.targetTopicId == selectedId)
                        if (!touchesSelected && !subgraphFocused) {
                            drawLine(
                                color = outlineColor.copy(alpha = 0.45f),
                                start = start,
                                end = end,
                                strokeWidth = 2.2f,
                                cap = StrokeCap.Round,
                            )
                        }
                    }

                    visibleEdges.forEach { conn ->
                        val start = posById[conn.sourceTopicId] ?: return@forEach
                        val end = posById[conn.targetTopicId] ?: return@forEach
                        val touchesSelected = subgraphFocused || (selectedId != null &&
                            (conn.sourceTopicId == selectedId || conn.targetTopicId == selectedId))
                        if (touchesSelected) {
                            val relColor = relationshipEdgeColor(conn.relationshipType, extra.isDark)
                            drawDirectedEdge(
                                start = start,
                                end = end,
                                color = relColor,
                                dashed = conn.relationshipType == RelationshipType.CONTRASTS_WITH,
                                dashEffect = dashEffect,
                                nodeOffsetPx = 15.dp.toPx(),
                            )
                        }
                    }

                    // Draw topic nodes
                    normalizedLayouts.forEach { item ->
                        val pos = posById[item.node.lesson.id] ?: return@forEach
                        val isSelected = item.node.lesson.id == selectedId
                        val domainColor = nodeColorMap[item.node.lesson.id] ?: primaryColor
                        val statusColor = statusColorMap[item.node.lesson.id] ?: outlineColor
                        val coreR = if (isSelected) 13.dp.toPx() else 9.5.dp.toPx()

                        // Halo ring for selected or status indicator
                        if (isSelected) {
                            drawCircle(
                                color = domainColor.copy(alpha = 0.24f),
                                radius = 21.dp.toPx(),
                                center = pos,
                            )
                        }

                        // Status ring
                        drawCircle(
                            color = statusColor,
                            radius = coreR + 3.dp.toPx(),
                            center = pos,
                            style = Stroke(width = if (item.node.hasAnyActivity) 3.dp.toPx() else 1.5.dp.toPx()),
                        )

                        // Node body
                        drawCircle(
                            color = if (item.node.hasAnyActivity) domainColor else domainColor.copy(alpha = 0.35f),
                            radius = coreR,
                            center = pos,
                        )

                        // Small attention dot when due or weak
                        if (item.node.needsReinforcement || item.node.isDueForReview) {
                            drawCircle(
                                color = onSurface,
                                radius = 3.2.dp.toPx(),
                                center = Offset(pos.x + coreR * 0.8f, pos.y - coreR * 0.8f),
                            )
                        }
                    }
                }
            }

            // Accessible interactive topic node chips (>=48dp touch height friendly)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                visibleNodes.forEach { node ->
                    val isSelected = node.lesson.id == selectedNode?.lesson?.id
                    val domainPalette = categoryVisualPalette(node.lesson.categoryId, extra.isDark)
                    val statusColor = statusColorMap[node.lesson.id] ?: outlineColor
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) domainPalette.container else extra.surfaceTinted,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) domainPalette.accent else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { onSelectNode(node.lesson.id) }
                            .testTag("map_node_chip_${node.lesson.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(statusColor),
                            )
                            Text(
                                text = node.lesson.title,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) domainPalette.onContainer else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopicInspectorPanel(
    selectedNode: KnowledgeGraphNode?,
    connections: List<ResolvedTopicConnection>,
    subgraphFocused: Boolean,
    language: AppLanguage,
    exp: ExperienceStrings,
    onToggleSubgraph: () -> Unit,
    onSelectNode: (String) -> Unit,
    onOpenLesson: (String, LessonStage) -> Unit,
    onOpenReview: (String) -> Unit,
    onOpenDecisionSimulator: (String?, String?) -> Unit,
    onOpenActionHistory: (String?, String?) -> Unit,
) {
    val extra = LocalCuyaColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    CuyaSectionHeader(title = exp.crossDomain.knowledgeMapSelectedTopicHeader)

    if (selectedNode == null) {
        EmptyStateCard(
            icon = Icons.Outlined.Hub,
            title = exp.crossDomain.knowledgeMapSelectedTopicHeader,
            subtitle = exp.crossDomain.knowledgeMapNoSelectionHint,
        )
        return
    }

    val lesson = selectedNode.lesson
    val palette = categoryVisualPalette(lesson.categoryId, extra.isDark)
    val statusColor = statusAccentColor(selectedNode.status, extra.isDark, primaryColor, extra.success, outlineColor)
    val statusLabel = topicNodeStatusLabel(exp, selectedNode.status)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("knowledge_map_inspector"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CategoryVisualEmblem(lesson.categoryId, size = 42.dp, iconSize = 20.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = lesson.categoryTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = statusColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                if (selectedNode.lastScorePercent != null) {
                    Text(
                        text = "${selectedNode.lastScorePercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (selectedNode.overdueDays > 0) {
                    Text(
                        text = fmt1(exp.learnReviewOverdueFormat, selectedNode.overdueDays),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Text(
                text = lesson.summaryIntro,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Action Buttons (all backed by real features, minimum 48.dp touch target)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { onOpenLesson(lesson.id, LessonStage.LEARN) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("map_open_lesson_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(exp.crossDomain.knowledgeMapOpenTopicAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onToggleSubgraph,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("map_focus_subgraph_button"),
                    ) {
                        Icon(Icons.Rounded.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (subgraphFocused) exp.crossDomain.knowledgeMapOverviewMode else exp.crossDomain.knowledgeMapFocusSubgraphAction,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { onOpenLesson(lesson.id, LessonStage.DECISION_LAB) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(exp.crossDomain.knowledgeMapOpenDecisionLabAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (selectedNode.hasAnyActivity) {
                        OutlinedButton(
                            onClick = { onOpenReview(lesson.id) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(exp.crossDomain.knowledgeMapStartReviewAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            val linkedScenarios = remember(lesson.id, language) { scenariosForLesson(lesson.id, language) }
            val linkedExperiments = remember(lesson.id, language) { experimentsForLesson(lesson.id, language) }
            if (linkedScenarios.isNotEmpty() || linkedExperiments.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = exp.practical.mapPracticalHeader.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        linkedScenarios.forEach { sc ->
                            OutlinedButton(
                                onClick = { onOpenDecisionSimulator(sc.id, lesson.id) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(sc.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (linkedExperiments.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { onOpenActionHistory(lesson.categoryId, lesson.id) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${exp.practical.actionHistoryOpenAction} (${linkedExperiments.size})")
                            }
                        }
                    }
                }
            }

            if (connections.isEmpty()) {
                Text(
                    text = exp.crossDomain.knowledgeMapNoConnectionsForTopic,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val incoming = connections.filter { !it.isOutgoingFromFocus }
                val outgoing = connections.filter { it.isOutgoingFromFocus }

                if (incoming.isNotEmpty()) {
                    Text(
                        text = exp.crossDomain.knowledgeMapIncomingHeader.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    incoming.forEach { item ->
                        ConnectionDetailCard(
                            resolved = item,
                            exp = exp,
                            onFocusRelated = { onSelectNode(item.relatedLesson.id) },
                            onOpenRelated = { onOpenLesson(item.relatedLesson.id, LessonStage.LEARN) },
                        )
                    }
                }

                if (outgoing.isNotEmpty()) {
                    Text(
                        text = exp.crossDomain.knowledgeMapOutgoingHeader.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    outgoing.forEach { item ->
                        ConnectionDetailCard(
                            resolved = item,
                            exp = exp,
                            onFocusRelated = { onSelectNode(item.relatedLesson.id) },
                            onOpenRelated = { onOpenLesson(item.relatedLesson.id, LessonStage.LEARN) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionDetailCard(
    resolved: ResolvedTopicConnection,
    exp: ExperienceStrings,
    onFocusRelated: () -> Unit,
    onOpenRelated: () -> Unit,
) {
    val extra = LocalCuyaColors.current
    val relColor = relationshipEdgeColor(resolved.connection.relationshipType, extra.isDark)
    val relLabel = relationshipTypeLabel(exp, resolved.connection.relationshipType)
    val statusLabel = topicNodeStatusLabel(exp, resolved.relatedStatus)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = extra.surfaceTinted,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onFocusRelated() },
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = CircleShape, color = relColor.copy(alpha = 0.14f)) {
                    Text(
                        text = relLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = relColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = "${resolved.relatedLesson.categoryTitle} • ${resolved.relatedLesson.title}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = resolved.connection.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (!resolved.connection.practicalExample.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = exp.crossDomain.knowledgeMapExampleLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = resolved.connection.practicalExample,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = resolved.connection.evidenceBasis,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable { onOpenRelated() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = exp.crossDomain.knowledgeMapOpenTopicAction,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KnowledgeMapLegendCard(exp: ExperienceStrings) {
    val extra = LocalCuyaColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = exp.crossDomain.knowledgeMapLegendTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TopicNodeStatus.entries.forEach { st ->
                    val col = statusAccentColor(st, extra.isDark, primaryColor, extra.success, outlineColor)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(col))
                        Text(
                            text = topicNodeStatusLabel(exp, st),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RelationshipType.entries.forEach { rel ->
                    val col = relationshipEdgeColor(rel, extra.isDark)
                    Surface(shape = CircleShape, color = col.copy(alpha = 0.12f)) {
                        Text(
                            text = relationshipTypeLabel(exp, rel),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = col,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun computeNormalizedGraphLayout(
    visibleNodes: List<KnowledgeGraphNode>,
    visibleEdges: List<ValidatedTopicConnection>,
    focusNodeId: String?,
    subgraphFocused: Boolean,
    domainOrder: List<String>,
): List<NormalizedNodeLayout> {
    if (visibleNodes.isEmpty()) return emptyList()
    if (visibleNodes.size == 1) {
        return listOf(NormalizedNodeLayout(visibleNodes.first(), 0.5f, 0.5f))
    }

    if (subgraphFocused && focusNodeId != null) {
        val centerNode = visibleNodes.firstOrNull { it.lesson.id == focusNodeId } ?: visibleNodes.first()
        val incomingIds = visibleEdges.filter { it.targetTopicId == focusNodeId }.map { it.sourceTopicId }.toSet()
        val incoming = visibleNodes.filter { it.lesson.id != focusNodeId && it.lesson.id in incomingIds }
        val outgoing = visibleNodes.filter { it.lesson.id != focusNodeId && it.lesson.id !in incomingIds }

        val placed = mutableListOf(NormalizedNodeLayout(centerNode, 0.5f, 0.5f))
        incoming.forEachIndexed { idx, node ->
            val y = if (incoming.size == 1) 0.5f else (0.15f + 0.7f * idx / (incoming.size - 1))
            placed += NormalizedNodeLayout(node, 0.14f, y)
        }
        outgoing.forEachIndexed { idx, node ->
            val y = if (outgoing.size == 1) 0.5f else (0.15f + 0.7f * idx / (outgoing.size - 1))
            placed += NormalizedNodeLayout(node, 0.86f, y)
        }
        return placed
    }

    val activeDomains = visibleNodes.map { it.lesson.categoryId }.distinct()
    val orderedDomains = domainOrder.filter { it in activeDomains } + activeDomains.filter { it !in domainOrder }
    val nodesByDomain = visibleNodes.groupBy { it.lesson.categoryId }

    val results = mutableListOf<NormalizedNodeLayout>()
    if (orderedDomains.size == 1) {
        val list = nodesByDomain[orderedDomains.first()].orEmpty()
        list.forEachIndexed { i, node ->
            val angle = -PI / 2.0 + 2.0 * PI * i / list.size.coerceAtLeast(1)
            results += NormalizedNodeLayout(
                node = node,
                nx = (0.5 + 0.34 * cos(angle)).toFloat().coerceIn(0.06f, 0.94f),
                ny = (0.5 + 0.34 * sin(angle)).toFloat().coerceIn(0.08f, 0.92f),
            )
        }
        return results
    }

    orderedDomains.forEachIndexed { domainIdx, domainId ->
        val clusterAngle = -PI / 2.0 + 2.0 * PI * domainIdx / orderedDomains.size.coerceAtLeast(1)
        val anchorX = 0.5 + 0.31 * cos(clusterAngle)
        val anchorY = 0.5 + 0.30 * sin(clusterAngle)
        val clusterNodes = nodesByDomain[domainId].orEmpty()
        clusterNodes.forEachIndexed { localIdx, node ->
            val spreadAngle = clusterAngle + ((localIdx - (clusterNodes.size - 1) / 2.0) * 0.62)
            val offsetR = if (clusterNodes.size <= 1) 0.0 else 0.12
            val nx = (anchorX + offsetR * cos(spreadAngle)).toFloat().coerceIn(0.05f, 0.95f)
            val ny = (anchorY + offsetR * sin(spreadAngle)).toFloat().coerceIn(0.07f, 0.93f)
            results += NormalizedNodeLayout(node, nx, ny)
        }
    }
    return results
}

private fun DrawScope.drawDirectedEdge(
    start: Offset,
    end: Offset,
    color: Color,
    dashed: Boolean,
    dashEffect: PathEffect,
    nodeOffsetPx: Float,
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val dist = hypot(dx, dy)
    if (dist <= nodeOffsetPx * 2f) return

    val ux = dx / dist
    val uy = dy / dist
    val lineStart = Offset(start.x + ux * nodeOffsetPx, start.y + uy * nodeOffsetPx)
    val lineEnd = Offset(end.x - ux * nodeOffsetPx, end.y - uy * nodeOffsetPx)

    drawLine(
        color = color.copy(alpha = 0.85f),
        start = lineStart,
        end = lineEnd,
        strokeWidth = 4.2f,
        cap = StrokeCap.Round,
        pathEffect = if (dashed) dashEffect else null,
    )

    val angle = atan2(dy, dx)
    val arrowLen = 11.dp.toPx()
    val spread = 0.45f
    val leftWing = Offset(
        x = lineEnd.x - arrowLen * cos(angle - spread),
        y = lineEnd.y - arrowLen * sin(angle - spread),
    )
    val rightWing = Offset(
        x = lineEnd.x - arrowLen * cos(angle + spread),
        y = lineEnd.y - arrowLen * sin(angle + spread),
    )
    val arrowPath = Path().apply {
        moveTo(lineEnd.x, lineEnd.y)
        lineTo(leftWing.x, leftWing.y)
        lineTo(rightWing.x, rightWing.y)
        close()
    }
    drawPath(path = arrowPath, color = color)
}

internal fun statusAccentColor(
    status: TopicNodeStatus,
    isDark: Boolean,
    primaryColor: Color,
    successColor: Color,
    outlineColor: Color,
): Color = when (status) {
    TopicNodeStatus.NOT_STARTED -> outlineColor
    TopicNodeStatus.STARTED -> if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    TopicNodeStatus.COMPLETED -> primaryColor
    TopicNodeStatus.REVIEWED -> if (isDark) Color(0xFF2DD4BF) else Color(0xFF0E7490)
    TopicNodeStatus.RETAINED -> successColor
    TopicNodeStatus.MASTERED -> if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
    TopicNodeStatus.NEEDS_REINFORCEMENT -> if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C)
}

internal fun relationshipEdgeColor(
    type: RelationshipType,
    isDark: Boolean,
): Color = when (type) {
    RelationshipType.PREREQUISITE -> if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
    RelationshipType.BUILDS_ON -> if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    RelationshipType.COMPLEMENTS -> if (isDark) Color(0xFF2DD4BF) else Color(0xFF0E7490)
    RelationshipType.APPLIES_TO -> if (isDark) Color(0xFF34D399) else Color(0xFF0F766E)
    RelationshipType.CONTRASTS_WITH -> if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
    RelationshipType.CAUSES_OR_INFLUENCES -> if (isDark) Color(0xFFA78BFA) else Color(0xFF6D28D9)
}
