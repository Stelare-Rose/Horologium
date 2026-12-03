@file:Suppress("FunctionName")

package cc.starrytea.horologium.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cc.starrytea.horologium.data.Store
import cc.starrytea.horologium.model.Project
import cc.starrytea.horologium.model.ProjectState
import cc.starrytea.horologium.model.color
import cc.starrytea.horologium.ui.components.AppIcon
import cc.starrytea.horologium.ui.icons.Check
import cc.starrytea.horologium.ui.icons.Folder
import cc.starrytea.horologium.ui.theme.IconSize
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.ui.theme.MaxMeasure
import cc.starrytea.horologium.ui.theme.Mix
import cc.starrytea.horologium.ui.theme.Radius
import cc.starrytea.horologium.ui.theme.Space
import cc.starrytea.horologium.ui.theme.thinBorder
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val COLOR_BAR_WIDTH = 4.dp
private val COMPLETED_FORMAT = DateTimeFormatter.ofPattern("d MMM yyyy")

@Composable
fun ProjectsScreen(modifier: Modifier = Modifier) {
    val projects by Store.projects.collectAsState()
    val sections = remember(projects) { projects.groupBy { it.state } }

    if (projects.isEmpty()) {
        EmptyProjects(modifier)
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Space.s4),
        verticalArrangement = Arrangement.spacedBy(Space.s2),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProjectState.entries.forEach { state ->
            val inSection = sections[state].orEmpty()
            if (inSection.isEmpty()) return@forEach

            item(key = "section-$state") {
                SectionHeader(
                    label = if (state == ProjectState.Active) "Active" else "Done",
                    count = inSection.size,
                    modifier = Modifier.measureWidth(),
                )
            }
            items(inSection, key = { it.id }) { project ->
                ProjectCard(project, modifier = Modifier.measureWidth())
            }
        }
    }
}

private fun Modifier.measureWidth() = fillMaxWidth().widthIn(max = MaxMeasure)

@Composable
private fun SectionHeader(
    label: String,
    count: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(top = Space.s3, bottom = Space.s1, start = Space.s1),
        horizontalArrangement = Arrangement.spacedBy(Space.s2),
    ) {
        Text(
            label,
            style = Magnolia.type.caption,
            color = Magnolia.colors.textSubtle,
        )
        Text(
            "$count",
            style = Magnolia.type.caption,
            color = Magnolia.colors.textSubtle.copy(alpha = Mix.S6),
        )
    }
}

@Composable
private fun ProjectCard(
    project: Project,
    modifier: Modifier = Modifier,
) {
    val done = project.state == ProjectState.Done
    val accent = project.color(Magnolia.colors.accent.full)
    val barColor = if (done) accent.copy(alpha = Mix.S5) else accent

    Card(
        modifier = modifier,
        shape = Radius.shapeMd,
        colors =
            CardDefaults.cardColors(
                containerColor = if (done) Magnolia.colors.neutrals.cream else Magnolia.colors.neutrals.foam,
                contentColor = Magnolia.colors.neutrals.text,
            ),
        border = thinBorder(),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawRect(color = barColor, size = Size(COLOR_BAR_WIDTH.toPx(), size.height))
                    }.padding(
                        start = Space.s4,
                        end = Space.s4,
                        top = Space.s3,
                        bottom = Space.s3,
                    ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.s3),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    project.name,
                    style = Magnolia.type.displayLg,
                    color = if (done) Magnolia.colors.textMuted else Magnolia.colors.neutrals.highlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (done) {
                    Text(
                        completedLabel(project.completedDate),
                        style = Magnolia.type.caption,
                        color = Magnolia.colors.textSubtle,
                    )
                }
            }
            if (done) {
                AppIcon(
                    icon = Check,
                    contentDescription = "Done",
                    size = IconSize.sm,
                    tint = Magnolia.colors.success.full,
                )
            }
        }
    }
}

@Composable
private fun EmptyProjects(modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(Space.s5),
        verticalArrangement = Arrangement.spacedBy(Space.s2, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppIcon(
            icon = Folder,
            contentDescription = null,
            size = IconSize.md,
            tint = Magnolia.colors.textSubtle,
        )
        Text(
            "No projects yet",
            style = Magnolia.type.displayLg,
            color = Magnolia.colors.textSubtle,
        )
        Text(
            "Define one from the CLI, then pull to refresh.",
            style = Magnolia.type.small,
            color = Magnolia.colors.textSubtle,
            textAlign = TextAlign.Center,
        )
    }
}

private fun completedLabel(date: LocalDate?): String = date?.let { "Completed ${COMPLETED_FORMAT.format(it)}" } ?: "Completed"
