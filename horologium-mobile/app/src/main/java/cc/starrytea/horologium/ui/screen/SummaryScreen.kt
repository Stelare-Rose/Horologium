@file:Suppress("FunctionName")

package cc.starrytea.horologium.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cc.starrytea.horologium.data.DaySummary
import cc.starrytea.horologium.data.ProjectTotal
import cc.starrytea.horologium.data.Store
import cc.starrytea.horologium.data.TagTotal
import cc.starrytea.horologium.data.TimelineEntry
import cc.starrytea.horologium.model.color
import cc.starrytea.horologium.ui.LocalNow
import cc.starrytea.horologium.ui.components.TagDot
import cc.starrytea.horologium.ui.formatDuration
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.ui.theme.MaxMeasure
import cc.starrytea.horologium.ui.theme.Mix
import cc.starrytea.horologium.ui.theme.Radius
import cc.starrytea.horologium.ui.theme.Space
import cc.starrytea.horologium.ui.theme.thinBorder
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val TRACK_HEIGHT = 10.dp
private val SWATCH = 10.dp
private val TIME_COLUMN = 52.dp
private val RULE_TRACKED = 3.dp
private val RULE_UNTRACKED = 1.dp
private val ENTRY_MIN_HEIGHT = 56.dp
private val CLOCK_FORMAT = DateTimeFormatter.ofPattern("HH:mm")
private val DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE d MMMM")

@Composable
fun SummaryScreen(modifier: Modifier = Modifier) {
    var date by remember { mutableStateOf(LocalDate.now()) }
    val revision by Store.revision.collectAsState()
    val summary by produceState<DaySummary?>(null, date, revision) {
        value = Store.daySummary(date)
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Space.s4),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.s4),
    ) {
        val measure =
            Modifier
                .widthIn(max = MaxMeasure)
                .fillMaxWidth()

        val current = summary

        DayHeader(
            date = date,
            trackedMillis = current?.trackedWith(LocalNow.current) ?: 0L,
            onPrevious = { date = date.minusDays(1) },
            onNext = { date = date.plusDays(1) },
            modifier = measure,
        )

        if (current == null) return@Column

        Panel(measure) {
            SectionTitle("By project")
            ProjectBars(current.projects)
        }

        Panel(measure) {
            SectionTitle("By tag")
            TagBars(current.tags)
        }

        Panel(measure) {
            SectionTitle("Timeline")
            Timeline(current.timeline)
        }
    }
}

@Composable
private fun DayHeader(
    date: LocalDate,
    trackedMillis: Long,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = LocalDate.now()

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
        Row(
            modifier = Modifier.padding(Space.s3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onPrevious) {
                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Previous day")
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    dayLabel(date, today),
                    style = Magnolia.type.caption,
                    color = Magnolia.colors.textSubtle,
                    textAlign = TextAlign.Center,
                )
                Text(
                    formatDuration(trackedMillis),
                    style = Magnolia.type.display2xl,
                    color = Magnolia.colors.neutrals.highlight,
                    maxLines = 1,
                )
            }
            IconButton(onClick = onNext, enabled = date.isBefore(today)) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next day")
            }
        }
    }
}

private fun dayLabel(
    date: LocalDate,
    today: LocalDate,
): String =
    when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> DATE_FORMAT.format(date)
    }

@Composable
private fun Panel(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(Space.s4),
        ) {
            content()
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = Magnolia.type.caption, color = Magnolia.colors.textSubtle)
}

@Composable
private fun Empty(text: String) {
    Text(text, style = Magnolia.type.small, color = Magnolia.colors.textSubtle)
}

@Composable
private fun ProjectBars(projects: List<ProjectTotal>) {
    if (projects.isEmpty()) {
        Empty("No tracked time")
        return
    }

    val peak = projects.maxOf { it.millis }
    Column(verticalArrangement = Arrangement.spacedBy(Space.s3)) {
        projects.forEach { total ->
            MeterRow(
                label = total.project?.name ?: "No project",
                millis = total.millis,
                peak = peak,
                color =
                    total.project?.color(Magnolia.colors.accent.full)
                        ?: Magnolia.colors.neutrals.subtext2,
            )
        }
    }
}

@Composable
private fun TagBars(tags: List<TagTotal>) {
    if (tags.isEmpty()) {
        Empty("No tagged time")
        return
    }

    val peak = tags.maxOf { it.millis }
    Column(verticalArrangement = Arrangement.spacedBy(Space.s3)) {
        tags.forEach { total ->
            MeterRow(
                label = total.tag.name,
                millis = total.millis,
                peak = peak,
                color = total.tag.color(Magnolia.colors.accent.full),
            )
        }
    }
}

@Composable
private fun MeterRow(
    label: String,
    millis: Long,
    peak: Long,
    color: Color,
) {
    val fraction = if (peak <= 0L) 0f else millis.toFloat() / peak.toFloat()

    Column(verticalArrangement = Arrangement.spacedBy(Space.s1)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Space.s3),
        ) {
            Text(
                label,
                style = Magnolia.type.bodyStrong,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                formatDuration(millis),
                style = Magnolia.type.body,
                color = Magnolia.colors.textMuted,
            )
        }
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(TRACK_HEIGHT)
                    .clip(Radius.shapeFull)
                    .background(color.copy(alpha = Mix.S2)),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(Radius.shapeFull)
                        .background(color),
            )
        }
    }
}

@Composable
private fun Timeline(entries: List<TimelineEntry>) {
    if (entries.isEmpty()) {
        Empty("Nothing logged on this day")
        return
    }

    val zone = ZoneId.systemDefault()
    Column {
        entries.forEach { entry ->
            when (entry) {
                is TimelineEntry.Tracked -> TrackedEntry(entry, zone)
                is TimelineEntry.Untracked -> UntrackedEntry(entry, zone)
            }
        }
    }
}

@Composable
private fun TrackedEntry(
    entry: TimelineEntry.Tracked,
    zone: ZoneId,
) {
    val color = entry.project?.color(Magnolia.colors.accent.full) ?: Magnolia.colors.accent.full

    EntryRow(
        clock = CLOCK_FORMAT.format(entry.start.atZone(zone)),
        ruleColor = color,
        ruleWidth = RULE_TRACKED,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Space.s3),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Space.s1),
            ) {
                Text(
                    entry.name,
                    style = Magnolia.type.bodyStrong,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                EntryMeta(entry, color)
            }
            Text(
                if (entry.running) "running" else formatDuration(entry.millis),
                style = Magnolia.type.body,
                color = if (entry.running) Magnolia.colors.accent.full else Magnolia.colors.textMuted,
            )
        }
    }
}

@Composable
private fun EntryMeta(
    entry: TimelineEntry.Tracked,
    projectColor: Color,
) {
    if (entry.project == null && entry.tags.isEmpty()) return

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.s2),
    ) {
        entry.project?.let { project ->
            Box(
                modifier =
                    Modifier
                        .size(SWATCH)
                        .background(projectColor, Radius.shapeFull),
            )
            Text(
                project.name,
                style = Magnolia.type.caption,
                color = Magnolia.colors.textSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (entry.tags.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s1)) {
                entry.tags.forEach { TagDot(it) }
            }
            Text(
                entry.tags.joinToString(", ") { it.name },
                style = Magnolia.type.caption,
                color = Magnolia.colors.textSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun UntrackedEntry(
    entry: TimelineEntry.Untracked,
    zone: ZoneId,
) {
    EntryRow(
        clock = CLOCK_FORMAT.format(entry.start.atZone(zone)),
        ruleColor = Magnolia.colors.border,
        ruleWidth = RULE_UNTRACKED,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Space.s3),
        ) {
            Text(
                "untracked",
                style = Magnolia.type.small,
                color = Magnolia.colors.textSubtle,
                modifier = Modifier.weight(1f),
            )
            Text(
                formatDuration(entry.millis),
                style = Magnolia.type.small,
                color = Magnolia.colors.textSubtle,
            )
        }
    }
}

@Composable
private fun EntryRow(
    clock: String,
    ruleColor: Color,
    ruleWidth: Dp,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.heightIn(min = ENTRY_MIN_HEIGHT),
        horizontalArrangement = Arrangement.spacedBy(Space.s3),
    ) {
        Text(
            clock,
            style = Magnolia.type.mono,
            color = Magnolia.colors.textSubtle,
            modifier = Modifier.width(TIME_COLUMN),
        )
        Box(
            modifier =
                Modifier
                    .width(ruleWidth)
                    .fillMaxHeight()
                    .clip(Radius.shapeFull)
                    .background(ruleColor),
        )
        Box(modifier = Modifier.padding(bottom = Space.s3)) { content() }
    }
}
