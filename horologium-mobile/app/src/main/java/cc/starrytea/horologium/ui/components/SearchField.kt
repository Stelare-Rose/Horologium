@file:Suppress("FunctionName")

package cc.starrytea.horologium.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cc.starrytea.horologium.data.Store
import cc.starrytea.horologium.data.Suggestion
import cc.starrytea.horologium.model.color
import cc.starrytea.horologium.ui.icons.Clock
import cc.starrytea.horologium.ui.icons.Folder
import cc.starrytea.horologium.ui.theme.Borders
import cc.starrytea.horologium.ui.theme.IconSize
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.ui.theme.Radius
import cc.starrytea.horologium.ui.theme.Space
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import cc.starrytea.horologium.ui.icons.Tag as TagIcon

private val DEBOUNCE = 150.milliseconds
private val SUGGESTIONS_MAX_HEIGHT = 220.dp

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onPick: (Suggestion) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "What are you working on?",
    onSubmit: () -> Unit = {},
) {
    var suggestions by remember { mutableStateOf<List<Suggestion>>(emptyList()) }

    LaunchedEffect(value) {
        delay(DEBOUNCE)
        suggestions = Store.search(value)
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Space.s2)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, style = Magnolia.type.body) },
            textStyle = Magnolia.type.body,
            shape = Radius.shapeMd,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Magnolia.colors.accent.full,
                    unfocusedBorderColor = Magnolia.colors.border,
                    focusedContainerColor = Magnolia.colors.neutrals.foam,
                    unfocusedContainerColor = Magnolia.colors.neutrals.foam,
                    cursorColor = Magnolia.colors.accent.full,
                ),
        )

        AnimatedVisibility(visible = suggestions.isNotEmpty()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = SUGGESTIONS_MAX_HEIGHT)
                        .clip(Radius.shapeMd)
                        .background(Magnolia.colors.neutrals.foam)
                        .border(Borders.thin, Magnolia.colors.border, Radius.shapeMd)
                        .verticalScroll(rememberScrollState()),
            ) {
                suggestions.forEach { suggestion ->
                    SuggestionRow(suggestion, onClick = { onPick(suggestion) })
                }
            }
        }
    }
}

@Composable
private fun SuggestionRow(
    suggestion: Suggestion,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = Space.s3, vertical = Space.s3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.s3),
    ) {
        when (suggestion) {
            is Suggestion.RecordName -> {
                AppIcon(
                    icon = Clock,
                    contentDescription = "Previous record",
                    size = IconSize.sm,
                    tint = Magnolia.colors.textSubtle,
                )
                Column(verticalArrangement = Arrangement.spacedBy(Space.s1)) {
                    SuggestionLabel(suggestion.name)
                    RecordContext(suggestion)
                }
            }

            is Suggestion.ProjectMatch -> {
                AppIcon(
                    icon = Folder,
                    contentDescription = "Project",
                    size = IconSize.sm,
                    tint = suggestion.project.color(Magnolia.colors.accent.full),
                )
                SuggestionLabel(suggestion.project.name)
            }

            is Suggestion.TagMatch -> {
                AppIcon(
                    icon = TagIcon,
                    contentDescription = "Tag",
                    size = IconSize.sm,
                    tint = suggestion.tag.color(Magnolia.colors.accent.full),
                )
                SuggestionLabel(suggestion.tag.name)
            }
        }
    }
}

@Composable
private fun RecordContext(suggestion: Suggestion.RecordName) {
    val project = suggestion.project
    if (project == null && suggestion.tags.isEmpty()) return

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.s2),
    ) {
        if (project != null) {
            AppIcon(
                icon = Folder,
                contentDescription = null,
                size = IconSize.sm,
                tint = project.color(Magnolia.colors.accent.full),
            )
            Text(
                project.name,
                style = Magnolia.type.caption,
                color = Magnolia.colors.textSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (suggestion.tags.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s1)) {
                suggestion.tags.forEach { TagDot(it) }
            }
            Text(
                suggestion.tags.joinToString(", ") { it.name },
                style = Magnolia.type.caption,
                color = Magnolia.colors.textSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SuggestionLabel(text: String) {
    Text(
        text,
        style = Magnolia.type.body,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
