@file:Suppress("FunctionName")

package cc.starrytea.horologium.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cc.starrytea.horologium.data.Suggestion
import cc.starrytea.horologium.model.Project
import cc.starrytea.horologium.model.Record
import cc.starrytea.horologium.model.RecordStatus
import cc.starrytea.horologium.model.Tag
import cc.starrytea.horologium.model.color
import cc.starrytea.horologium.ui.elapsedSince
import cc.starrytea.horologium.ui.icons.Folder
import cc.starrytea.horologium.ui.theme.Borders
import cc.starrytea.horologium.ui.theme.IconSize
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.ui.theme.Motion
import cc.starrytea.horologium.ui.theme.Radius
import cc.starrytea.horologium.ui.theme.Space
import cc.starrytea.horologium.wrapper.Horologium
import kotlinx.coroutines.launch
import cc.starrytea.horologium.ui.icons.Tag as TagIcon

private val STOP_GLYPH = 10.dp

@Composable
fun EventBar(
    latest: Record?,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    var name by remember { mutableStateOf("") }
    var project by remember { mutableStateOf<Project?>(null) }
    var tags by remember { mutableStateOf<List<Tag>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }

    val running = latest?.takeIf { it.status == RecordStatus.Active }

    LaunchedEffect(expanded) {
        if (expanded) focusRequester.requestFocus() else focusManager.clearFocus()
    }

    fun submit(action: suspend () -> Boolean) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                if (action()) {
                    name = ""
                    project = null
                    tags = emptyList()
                    onExpandedChange(false)
                }
            } finally {
                busy = false
            }
        }
    }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(Magnolia.colors.neutrals.cream)
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
    ) {
        HorizontalDivider(color = Magnolia.colors.border)

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(Motion.base, easing = Motion.ease)) + fadeIn(),
            exit = shrinkVertically(tween(Motion.base, easing = Motion.ease)) + fadeOut(),
        ) {
            Composer(
                name = name,
                project = project,
                tags = tags,
                busy = busy,
                canStop = running != null,
                focusRequester = focusRequester,
                onNameChange = { name = it },
                onPick = { suggestion ->
                    when (suggestion) {
                        is Suggestion.RecordName -> {
                            name = suggestion.name
                            suggestion.project?.let { project = it }
                            tags = (tags + suggestion.tags).distinctBy { it.id }
                        }

                        is Suggestion.ProjectMatch -> {
                            project = suggestion.project
                        }

                        is Suggestion.TagMatch -> {
                            if (tags.none { it.id == suggestion.tag.id }) {
                                tags = tags + suggestion.tag
                            }
                        }
                    }
                },
                onClearProject = { project = null },
                onRemoveTag = { tag -> tags = tags.filterNot { it.id == tag.id } },
                onStart = { submit { Horologium.start(name, tags, project) } },
                onStop = { submit { Horologium.stop(name) } },
            )
        }

        CollapsedBar(
            running = running,
            expanded = expanded,
            busy = busy,
            onToggle = { onExpandedChange(!expanded) },
            onStop = { submit { Horologium.stop(name) } },
        )
    }
}

@Composable
private fun CollapsedBar(
    running: Record?,
    expanded: Boolean,
    busy: Boolean,
    onToggle: () -> Unit,
    onStop: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(horizontal = Space.s4, vertical = Space.s3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.s3),
    ) {
        if (running == null) {
            Text(
                if (expanded) "Pick something to track" else "Start tracking",
                style = Magnolia.type.bodyStrong,
                color = Magnolia.colors.textMuted,
                modifier = Modifier.weight(1f),
            )
        } else {
            Box(
                modifier =
                    Modifier
                        .size(STOP_GLYPH)
                        .background(
                            running.tags
                                .firstOrNull()
                                ?.color(Magnolia.colors.accent.full)
                                ?: Magnolia.colors.accent.full,
                            Radius.shapeFull,
                        ),
            )
            Text(
                running.name,
                style = Magnolia.type.bodyStrong,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                elapsedSince(running.start),
                style = Magnolia.type.displayLg,
                color = Magnolia.colors.accent.full,
            )
            if (!expanded) {
                Spacer(Modifier.width(Space.s1))
                StopGlyph(enabled = !busy, onClick = onStop)
            }
        }
    }
}

@Composable
private fun StopGlyph(
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .size(IconSize.md + Space.s3)
                .background(
                    Magnolia.colors.error.full
                        .copy(alpha = 0.15f),
                    Radius.shapeFull,
                ).clickable(enabled = enabled, onClick = onClick),
    ) {
        Box(
            modifier =
                Modifier
                    .size(STOP_GLYPH)
                    .background(Magnolia.colors.error.full, Radius.shapeSm),
        )
    }
}

@Composable
private fun Composer(
    name: String,
    project: Project?,
    tags: List<Tag>,
    busy: Boolean,
    canStop: Boolean,
    focusRequester: FocusRequester,
    onNameChange: (String) -> Unit,
    onPick: (Suggestion) -> Unit,
    onClearProject: () -> Unit,
    onRemoveTag: (Tag) -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = Space.s4, vertical = Space.s3),
        verticalArrangement = Arrangement.spacedBy(Space.s3),
    ) {
        SearchField(
            value = name,
            onValueChange = onNameChange,
            onPick = onPick,
            onSubmit = onStart,
            modifier = Modifier.focusRequester(focusRequester),
        )

        Selections(
            project = project,
            tags = tags,
            onClearProject = onClearProject,
            onRemoveTag = onRemoveTag,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(Space.s2)) {
            Button(
                onClick = onStart,
                enabled = name.isNotBlank() && !busy,
                shape = Radius.shapeMd,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = Magnolia.colors.accent.full,
                        contentColor = Magnolia.colors.neutrals.highlight,
                    ),
                modifier = Modifier.weight(1f),
            ) {
                Text(if (busy) "Working…" else "Start", style = Magnolia.type.bodyStrong)
            }
            OutlinedButton(
                onClick = onStop,
                enabled = canStop && !busy,
                shape = Radius.shapeMd,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Magnolia.colors.error.full),
                modifier = Modifier.weight(1f),
            ) {
                Text("Stop", style = Magnolia.type.bodyStrong)
            }
        }

        Text(
            "The name applies to whichever you press. Starting also stops what is running.",
            style = Magnolia.type.caption,
            color = Magnolia.colors.textSubtle,
        )
    }
}

@Composable
private fun Selections(
    project: Project?,
    tags: List<Tag>,
    onClearProject: () -> Unit,
    onRemoveTag: (Tag) -> Unit,
) {
    if (project == null && tags.isEmpty()) return

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Space.s2),
        verticalArrangement = Arrangement.spacedBy(Space.s2),
    ) {
        if (project != null) {
            AppIcon(
                icon = Folder,
                contentDescription = "Project",
                size = IconSize.sm,
                modifier = Modifier.align(BiasAlignment.Vertical(0f)),
            )
            Chip(
                color = project.color(Magnolia.colors.accent.full),
                onRemove = onClearProject,
                removeLabel = "Clear ${project.name}",
            ) {
                Text(project.name, maxLines = 1)
            }
        }
        if (tags.isNotEmpty()) {
            AppIcon(
                icon = TagIcon,
                contentDescription = "Tags",
                size = IconSize.sm,
                modifier = Modifier.align(BiasAlignment.Vertical(0f)),
            )
            tags.forEach { tag ->
                TagChip(tag, size = ChipSize.Md, onRemove = { onRemoveTag(tag) })
            }
        }
    }
}
