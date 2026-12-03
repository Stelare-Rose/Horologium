package cc.starrytea.horologium.data

import cc.starrytea.horologium.model.Project
import cc.starrytea.horologium.model.Tag
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DayRecord(
    val name: String,
    val active: Boolean,
    val start: Instant,
    val end: Instant?,
    val project: Project?,
    val tags: List<Tag>,
)

sealed interface TimelineEntry {
    val start: Instant
    val end: Instant

    val millis: Long get() = end.toEpochMilli() - start.toEpochMilli()

    data class Tracked(
        override val start: Instant,
        override val end: Instant,
        val name: String,
        val project: Project?,
        val tags: List<Tag>,
        val running: Boolean,
    ) : TimelineEntry

    data class Untracked(
        override val start: Instant,
        override val end: Instant,
    ) : TimelineEntry
}

data class ProjectTotal(
    val project: Project?,
    val millis: Long,
)

data class TagTotal(
    val tag: Tag,
    val millis: Long,
)

data class DaySummary(
    val date: LocalDate,
    val computedAt: Instant,
    val running: Boolean,
    val trackedMillis: Long,
    val projects: List<ProjectTotal>,
    val tags: List<TagTotal>,
    val timeline: List<TimelineEntry>,
) {
    fun trackedWith(now: Instant): Long =
        trackedMillis +
            if (running) (now.toEpochMilli() - computedAt.toEpochMilli()).coerceAtLeast(0L) else 0L
}

private data class Clamped(
    val record: DayRecord,
    val from: Instant,
    val to: Instant,
)

fun summarizeDay(
    records: List<DayRecord>,
    date: LocalDate,
    zone: ZoneId,
    now: Instant,
): DaySummary {
    val dayStart = date.atStartOfDay(zone).toInstant()
    val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant()
    val horizon = minOf(dayEnd, now).coerceAtLeast(dayStart)
    val live = now.isBefore(dayEnd)

    val clamped =
        records
            .mapNotNull { record ->
                val from = maxOf(record.start, dayStart)
                val to = minOf(record.end ?: now, horizon)
                if (to.isAfter(from)) Clamped(record, from, to) else null
            }.sortedBy { it.from }

    val timeline = merge(fill(clamped, dayStart, horizon, live))
    val tracked = timeline.filterIsInstance<TimelineEntry.Tracked>()

    return DaySummary(
        date = date,
        computedAt = now,
        running = tracked.any { it.running },
        trackedMillis = tracked.sumOf { it.millis },
        projects =
            tracked
                .groupBy { it.project?.id }
                .map { (_, group) -> ProjectTotal(group.first().project, group.sumOf { it.millis }) }
                .sortedByDescending { it.millis },
        tags =
            tracked
                .flatMap { entry -> entry.tags.map { it to entry.millis } }
                .groupBy { (tag, _) -> tag.id }
                .map { (_, pairs) -> TagTotal(pairs.first().first, pairs.sumOf { it.second }) }
                .sortedByDescending { it.millis },
        timeline = timeline,
    )
}

private fun fill(
    clamped: List<Clamped>,
    dayStart: Instant,
    horizon: Instant,
    live: Boolean,
): List<TimelineEntry> =
    buildList {
        var cursor = dayStart
        clamped.forEach { span ->
            if (span.from.isAfter(cursor)) add(TimelineEntry.Untracked(cursor, span.from))
            add(
                if (span.record.active) {
                    TimelineEntry.Tracked(
                        start = span.from,
                        end = span.to,
                        name = span.record.name,
                        project = span.record.project,
                        tags = span.record.tags,
                        running = span.record.end == null && live,
                    )
                } else {
                    TimelineEntry.Untracked(span.from, span.to)
                },
            )
            cursor = maxOf(cursor, span.to)
        }
        if (horizon.isAfter(cursor)) add(TimelineEntry.Untracked(cursor, horizon))
    }

private fun merge(entries: List<TimelineEntry>): List<TimelineEntry> =
    entries.fold(mutableListOf()) { acc, entry ->
        val previous = acc.lastOrNull()
        if (entry is TimelineEntry.Untracked && previous is TimelineEntry.Untracked) {
            acc[acc.lastIndex] = TimelineEntry.Untracked(previous.start, entry.end)
        } else {
            acc.add(entry)
        }
        acc
    }
