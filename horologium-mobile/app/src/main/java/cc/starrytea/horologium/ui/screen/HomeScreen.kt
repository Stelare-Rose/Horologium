@file:Suppress("FunctionName")

package cc.starrytea.horologium.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import cc.starrytea.horologium.data.Store
import cc.starrytea.horologium.model.Project
import cc.starrytea.horologium.model.Record
import cc.starrytea.horologium.model.RecordStatus
import cc.starrytea.horologium.model.Tag
import cc.starrytea.horologium.model.color
import cc.starrytea.horologium.ui.components.AppIcon
import cc.starrytea.horologium.ui.components.Chip
import cc.starrytea.horologium.ui.components.ChipSize
import cc.starrytea.horologium.ui.components.TagChip
import cc.starrytea.horologium.ui.elapsedSince
import cc.starrytea.horologium.ui.icons.Folder
import cc.starrytea.horologium.ui.theme.IconSize
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.ui.theme.MaxMeasure
import cc.starrytea.horologium.ui.theme.Radius
import cc.starrytea.horologium.ui.theme.Space
import cc.starrytea.horologium.ui.theme.thinBorder
import cc.starrytea.horologium.ui.icons.Tag as TagIcon

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val active by Store.active.collectAsState()

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(Space.s4)
                .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        RunningCard(
            record = active,
            modifier =
                Modifier
                    .widthIn(max = MaxMeasure)
                    .fillMaxWidth(),
        )
    }
}

@Composable
fun RunningCard(
    record: Record?,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = Radius.shapeLg,
        colors =
            CardDefaults.cardColors(
                containerColor = Magnolia.colors.neutrals.foam,
                contentColor = Magnolia.colors.neutrals.text,
            ),
        border = thinBorder(),
    ) {
        Column(
            modifier = Modifier.padding(Space.s5),
            verticalArrangement = Arrangement.spacedBy(Space.s3),
        ) {
            if (record == null) {
                Text(
                    "Nothing running",
                    style = Magnolia.type.displayLg,
                    color = Magnolia.colors.textSubtle,
                )
            } else {
                RunningHeader(record)
                TagsSection(record.tags)
                ProjectSection(record.project)
            }
        }
    }
}

@Composable
private fun RunningHeader(record: Record) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.s4),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (record.status == RecordStatus.Active) "Currently Running" else "Stopped",
                style = Magnolia.type.caption,
                color = Magnolia.colors.textSubtle,
            )
            Text(
                record.name,
                style = Magnolia.type.displayXl,
                color = Magnolia.colors.neutrals.highlight,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            elapsedSince(record.start),
            style = Magnolia.type.displayLg,
            color = Magnolia.colors.accent.full,
        )
    }
}

@Composable
private fun TagsSection(tags: List<Tag>) {
    if (tags.isEmpty()) return

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Space.s2),
        verticalArrangement = Arrangement.spacedBy(Space.s2),
    ) {
        AppIcon(
            icon = TagIcon,
            contentDescription = "Tags",
            modifier =
                Modifier
                    .size(IconSize.md)
                    .align(Alignment.CenterVertically),
        )
        tags.forEach { TagChip(it, size = ChipSize.Md) }
    }
}

@Composable
private fun ProjectSection(project: Project?) {
    if (project == null) return

    Row(horizontalArrangement = Arrangement.spacedBy(Space.s2)) {
        AppIcon(
            icon = Folder,
            contentDescription = "Project",
            modifier =
                Modifier
                    .size(IconSize.md)
                    .align(Alignment.CenterVertically),
        )
        Chip(color = project.color(Magnolia.colors.accent.full)) {
            Text(project.name, maxLines = 1)
        }
    }
}
