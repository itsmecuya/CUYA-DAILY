package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.i18n.fmt1
import com.example.model.LessonStage
import com.example.ui.CuyaUiState
import com.example.ui.components.CuyaLessonCard
import com.example.ui.components.EmptyStateCard

@Composable
fun BookmarksScreen(
    state: CuyaUiState,
    onBack: () -> Unit,
    onOpenLesson: (String, LessonStage) -> Unit,
    onOpenLearn: () -> Unit,
    onToggleBookmark: (String) -> Boolean,
) {
    BackHandler { onBack() }

    val strings = state.strings
    val exp = state.exp
    var selectedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var undoTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    val filtered = remember(state.bookmarkedLessons, selectedCategoryId) {
        if (selectedCategoryId == null) state.bookmarkedLessons
        else state.bookmarkedLessons.filter { it.categoryId == selectedCategoryId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.backCd)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.bookmarksTitle, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(exp.bookmarksSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (undoTarget != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = fmt1(strings.bookmarksUndoBannerFormat, undoTarget!!.second),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onToggleBookmark(undoTarget!!.first)
                            undoTarget = null
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.undoLabel)
                    }
                }
            }
        }

        if (state.bookmarkedLessons.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChipPill(
                    label = strings.learnAllCategories,
                    selected = selectedCategoryId == null,
                    onClick = { selectedCategoryId = null },
                )
                state.categories.forEach { cat ->
                    val active = selectedCategoryId == cat.id
                    FilterChipPill(
                        label = cat.title,
                        selected = active,
                        onClick = { selectedCategoryId = if (active) null else cat.id },
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Outlined.BookmarkBorder,
                title = strings.emptyBookmarksTitle,
                subtitle = strings.emptyBookmarksSubtitle,
                actionLabel = if (selectedCategoryId != null) strings.bookmarksClearFilterAction else strings.bookmarksExploreAction,
                onAction = {
                    if (selectedCategoryId != null) selectedCategoryId = null else onOpenLearn()
                },
            )
        } else {
            filtered.forEach { lesson ->
                CuyaLessonCard(
                    lesson = lesson,
                    strings = strings,
                    exp = exp,
                    onOpen = { onOpenLesson(lesson.id, LessonStage.LEARN) },
                    onToggleBookmark = {
                        val nowBookmarked = onToggleBookmark(lesson.id)
                        if (!nowBookmarked) {
                            undoTarget = lesson.id to lesson.title
                        } else if (undoTarget?.first == lesson.id) {
                            undoTarget = null
                        }
                    },
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
