package cc.starrytea.horologium.data

import cc.starrytea.horologium.model.Tag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private val ZONE = ZoneId.of("UTC")
private val DAY = LocalDate.of(2026, 12, 3)

private fun at(
    hours: Long,
    minutes: Long = 0,
): Instant =
    DAY
        .atStartOfDay(ZONE)
        .toInstant()
        .plus(Duration.ofHours(hours))
        .plus(Duration.ofMinutes(minutes))

private fun tag(name: String) = Tag(id = name, name = name, colors = emptyList())

private fun active(
    name: String,
    from: Instant,
    to: Instant?,
    tags: List<Tag> = emptyList(),
) = DayRecord(name = name, active = true, start = from, end = to, project = null, tags = tags)

private fun stop(
    from: Instant,
    to: Instant?,
) = DayRecord(name = "Untracked", active = false, start = from, end = to, project = null, tags = emptyList())

private fun summary(
    records: List<DayRecord>,
    now: Instant = at(23, 59),
    date: LocalDate = DAY,
) = summarizeDay(records, date, ZONE, now)

class SummarizeDayTest {
    @Test
    fun `gaps before, between and after records become untracked entries`() {
        val result =
            summary(
                listOf(
                    active("writing", at(9), at(11)),
                    stop(at(11), at(13)),
                    active("review", at(13), at(14)),
                ),
                now = at(20),
            )

        val kinds = result.timeline.map { it is TimelineEntry.Tracked }
        assertEquals(listOf(false, true, false, true, false), kinds)
        assertEquals(Duration.ofHours(3).toMillis(), result.trackedMillis)
    }

    @Test
    fun `consecutive untracked stretches are merged into one entry`() {
        val result =
            summary(
                listOf(
                    active("writing", at(9), at(10)),
                    stop(at(10), at(11)),
                ),
                now = at(12),
            )

        val untracked = result.timeline.filterIsInstance<TimelineEntry.Untracked>()
        assertEquals(2, untracked.size)
        assertEquals(at(10), untracked.last().start)
        assertEquals(at(12), untracked.last().end)
    }

    @Test
    fun `timeline covers the day contiguously with no holes`() {
        val result =
            summary(
                listOf(
                    active("writing", at(9), at(11)),
                    stop(at(11), at(13)),
                    active("review", at(13), null),
                ),
                now = at(15),
            )

        result.timeline.zipWithNext { a, b -> assertEquals(a.end, b.start) }
        assertEquals(at(0), result.timeline.first().start)
        assertEquals(at(15), result.timeline.last().end)
    }

    @Test
    fun `open record is clamped to now and marked running on the current day`() {
        val result = summary(listOf(active("writing", at(9), null)), now = at(11))
        val entry = result.timeline.filterIsInstance<TimelineEntry.Tracked>().single()

        assertEquals(at(11), entry.end)
        assertTrue(entry.running)
        assertTrue(result.running)
        assertEquals(Duration.ofHours(2).toMillis(), result.trackedMillis)
    }

    @Test
    fun `on a past day an open record is clamped to midnight and is not running`() {
        val result =
            summarizeDay(
                records = listOf(active("writing", at(22), null)),
                date = DAY,
                zone = ZONE,
                now = at(26),
            )
        val entry = result.timeline.filterIsInstance<TimelineEntry.Tracked>().single()

        assertEquals(at(24), entry.end)
        assertTrue(!entry.running)
        assertEquals(Duration.ofHours(2).toMillis(), result.trackedMillis)
    }

    @Test
    fun `a record spilling over midnight only counts its part of the day`() {
        val result = summary(listOf(active("writing", at(-2), at(1))), now = at(6))
        val entry = result.timeline.filterIsInstance<TimelineEntry.Tracked>().first()

        assertEquals(at(0), entry.start)
        assertEquals(Duration.ofHours(1).toMillis(), result.trackedMillis)
    }

    @Test
    fun `each tag gets the full duration of the record`() {
        val result =
            summary(
                listOf(
                    active("writing", at(9), at(11), listOf(tag("deep-work"), tag("admin"))),
                    active("review", at(11), at(12), listOf(tag("deep-work"))),
                ),
                now = at(13),
            )

        assertEquals(Duration.ofHours(3).toMillis(), result.tags.first { it.tag.id == "deep-work" }.millis)
        assertEquals(Duration.ofHours(2).toMillis(), result.tags.first { it.tag.id == "admin" }.millis)
        assertEquals(Duration.ofHours(3).toMillis(), result.trackedMillis)
    }

    @Test
    fun `tags and projects are sorted by descending time`() {
        val result =
            summary(
                listOf(
                    active("a", at(9), at(10), listOf(tag("small"))),
                    active("b", at(10), at(14), listOf(tag("big"))),
                ),
                now = at(15),
            )

        assertEquals(listOf("big", "small"), result.tags.map { it.tag.id })
    }

    @Test
    fun `an empty day is one untracked entry spanning the whole day`() {
        val result = summarizeDay(emptyList(), DAY, ZONE, at(30))

        assertEquals(1, result.timeline.size)
        assertEquals(at(0), result.timeline.single().start)
        assertEquals(at(24), result.timeline.single().end)
        assertEquals(0L, result.trackedMillis)
    }

    @Test
    fun `zero length records are dropped`() {
        val result = summary(listOf(active("blip", at(9), at(9))), now = at(10))

        assertEquals(1, result.timeline.size)
        assertTrue(result.timeline.single() is TimelineEntry.Untracked)
    }
}
