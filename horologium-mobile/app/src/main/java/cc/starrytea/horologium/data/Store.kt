package cc.starrytea.horologium.data

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import cc.starrytea.horologium.model.Colorscheme
import cc.starrytea.horologium.model.Project
import cc.starrytea.horologium.model.ProjectState
import cc.starrytea.horologium.model.Record
import cc.starrytea.horologium.model.RecordStatus
import cc.starrytea.horologium.model.Tag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

const val DATABASE_NAME = "main.db"

private const val LATEST_RECORD_SQL = """
    SELECT r.id          AS record_id,
           r.name        AS record_name,
           r.status      AS record_status,
           r.start       AS record_start,
           r."end"       AS record_end,
           p.id          AS project_id,
           p.name        AS project_name,
           p.color       AS project_color,
           p.state       AS project_state
    FROM Records r
    LEFT JOIN Projects p ON p.id = r.project
    ORDER BY r.start DESC
    LIMIT 1
"""

private const val RECORD_TAGS_SQL = """
    SELECT t.id, t.name, t.color
    FROM RecordsTags rt
    JOIN Tags t ON t.id = rt.tag_id
    WHERE rt.record_id = ?
    ORDER BY rt.position
"""

private const val PROJECTS_SQL = """
    SELECT id, name, color, state, completed_date
    FROM Projects
    ORDER BY CASE state WHEN 'active' THEN 0 ELSE 1 END,
             completed_date DESC,
             name COLLATE NOCASE
"""

private const val DAY_RECORDS_SQL = """
    SELECT r.id            AS record_id,
           r.name          AS record_name,
           r.status        AS record_status,
           r.start         AS record_start,
           r."end"         AS record_end,
           p.id            AS project_id,
           p.name          AS project_name,
           p.color         AS project_color,
           p.state         AS project_state
    FROM Records r
    LEFT JOIN Projects p ON p.id = r.project
    WHERE r.start < CAST(? AS INTEGER)
      AND (r."end" IS NULL OR r."end" > CAST(? AS INTEGER))
    ORDER BY r.start
"""

private const val DAY_TAGS_SQL = """
    SELECT rt.record_id    AS record_id,
           t.id            AS tag_id,
           t.name          AS tag_name,
           t.color         AS tag_color
    FROM RecordsTags rt
    JOIN Tags t ON t.id = rt.tag_id
    JOIN Records r ON r.id = rt.record_id
    WHERE r.start < CAST(? AS INTEGER)
      AND (r."end" IS NULL OR r."end" > CAST(? AS INTEGER))
    ORDER BY rt.position
"""

private val HASHED_TABLES = listOf("Projects", "Records", "Tags")
private const val STATE_HASH_BYTES = 4

private fun contentHashSql(table: String) = """SELECT id, content_hash FROM $table ORDER BY id"""

private const val SEARCH_LIMIT = 4

private const val SEARCH_RECENT_RECORDS_SQL = """
    SELECT r.id            AS record_id,
           r.name          AS record_name,
           MAX(r.start)    AS last_used,
           p.id            AS project_id,
           p.name          AS project_name,
           p.color         AS project_color,
           p.state         AS project_state
    FROM Records r
    LEFT JOIN Projects p ON p.id = r.project
    WHERE r.status = 'active'
      AND r.name IS NOT NULL
      AND r.name LIKE ? ESCAPE '\'
    GROUP BY r.name COLLATE NOCASE
    ORDER BY last_used DESC
    LIMIT $SEARCH_LIMIT
"""

private const val SEARCH_PROJECTS_SQL = """
    SELECT id, name, color, state, completed_date
    FROM Projects
    WHERE state = 'active'
      AND name LIKE ? ESCAPE '\'
    ORDER BY name COLLATE NOCASE
    LIMIT $SEARCH_LIMIT
"""

private const val SEARCH_TAGS_SQL = """
    SELECT id, name, color
    FROM Tags
    WHERE name LIKE ? ESCAPE '\'
    ORDER BY name COLLATE NOCASE
    LIMIT $SEARCH_LIMIT
"""

private data class RecentRow(
    val id: String,
    val name: String,
    val project: Project?,
)

object Store {
    private lateinit var databaseFile: File
    private var database: SQLiteDatabase? = null

    private val _latest = MutableStateFlow<Record?>(null)
    val latest: StateFlow<Record?> = _latest

    private val _projects = MutableStateFlow<List<Project>>(emptyList())
    val projects: StateFlow<List<Project>> = _projects

    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> = _revision

    private val _stateHash = MutableStateFlow<String?>(null)
    val stateHash: StateFlow<String?> = _stateHash

    fun init(context: Context) {
        databaseFile = context.getDatabasePath(DATABASE_NAME)
    }

    suspend fun refresh() =
        withContext(Dispatchers.IO) {
            _latest.value = queryLatestRecord()
            _projects.value = queryProjects()
            _stateHash.value = queryStateHash()
            _revision.value += 1
        }

    private fun queryStateHash(): String {
        val digest = MessageDigest.getInstance("SHA-256")
        HASHED_TABLES.forEach { table ->
            digest.update(table.toByteArray())
            database().rawQuery(contentHashSql(table), null).use { cursor ->
                while (cursor.moveToNext()) {
                    digest.update(cursor.getString(0).toByteArray())
                    val content: ByteArray? = cursor.getBlob(1)
                    if (content == null) digest.update(0) else digest.update(content)
                }
            }
        }
        return digest
            .digest()
            .take(STATE_HASH_BYTES)
            .joinToString("") { "%02x".format(it) }
    }

    suspend fun daySummary(date: LocalDate): DaySummary =
        withContext(Dispatchers.IO) {
            val zone = ZoneId.systemDefault()
            val dayStart = date.atStartOfDay(zone).toInstant()
            val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant()
            val args =
                arrayOf(
                    dayEnd.toEpochMilli().toString(),
                    dayStart.toEpochMilli().toString(),
                )

            val tagsByRecord = queryDayTags(args)
            summarizeDay(
                records = queryDayRecords(args, tagsByRecord),
                date = date,
                zone = zone,
                now = Instant.now(),
            )
        }

    private fun queryDayRecords(
        args: Array<String>,
        tagsByRecord: Map<String, List<Tag>>,
    ): List<DayRecord> =
        database().rawQuery(DAY_RECORDS_SQL, args).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    val id = cursor.string("record_id")
                    add(
                        DayRecord(
                            name = cursor.stringOrNull("record_name") ?: "Untracked",
                            active = recordStatusOf(cursor.string("record_status")) == RecordStatus.Active,
                            start = cursor.instant("record_start"),
                            end = cursor.instantOrNull("record_end"),
                            project = cursor.readProjectOrNull(),
                            tags = tagsByRecord[id].orEmpty(),
                        ),
                    )
                }
            }
        }

    private fun queryDayTags(args: Array<String>): Map<String, List<Tag>> =
        database()
            .rawQuery(DAY_TAGS_SQL, args)
            .use { cursor ->
                buildList {
                    while (cursor.moveToNext()) {
                        add(
                            cursor.string("record_id") to
                                Tag(
                                    id = cursor.string("tag_id"),
                                    name = cursor.string("tag_name"),
                                    colors = parseColors(cursor.stringOrNull("tag_color")),
                                ),
                        )
                    }
                }
            }.groupBy({ it.first }, { it.second })

    suspend fun search(query: String): List<Suggestion> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()

        return withContext(Dispatchers.IO) {
            val pattern = "%${escapeLike(trimmed)}%"
            buildList {
                addAll(searchRecentRecords(pattern))
                addAll(searchProjects(pattern).map { Suggestion.ProjectMatch(it) })
                addAll(searchTags(pattern).map { Suggestion.TagMatch(it) })
            }
        }
    }

    private fun searchRecentRecords(pattern: String): List<Suggestion.RecordName> {
        val rows =
            database().rawQuery(SEARCH_RECENT_RECORDS_SQL, arrayOf(pattern)).use { cursor ->
                buildList {
                    while (cursor.moveToNext()) {
                        add(
                            RecentRow(
                                id = cursor.string("record_id"),
                                name = cursor.string("record_name"),
                                project = cursor.readProjectOrNull(),
                            ),
                        )
                    }
                }
            }

        return rows.map { row ->
            Suggestion.RecordName(
                name = row.name,
                project = row.project,
                tags = queryTags(row.id),
            )
        }
    }

    private fun searchProjects(pattern: String): List<Project> =
        database().rawQuery(SEARCH_PROJECTS_SQL, arrayOf(pattern)).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        Project(
                            id = cursor.string("id"),
                            name = cursor.string("name"),
                            colors = parseColors(cursor.stringOrNull("color")),
                            state = projectStateOf(cursor.string("state")),
                            completedDate = cursor.localDateOrNull("completed_date"),
                        ),
                    )
                }
            }
        }

    private fun searchTags(pattern: String): List<Tag> =
        database().rawQuery(SEARCH_TAGS_SQL, arrayOf(pattern)).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        Tag(
                            id = cursor.string("id"),
                            name = cursor.string("name"),
                            colors = parseColors(cursor.stringOrNull("color")),
                        ),
                    )
                }
            }
        }

    fun close() {
        database?.close()
        database = null
    }

    @Synchronized
    private fun database(): SQLiteDatabase {
        database?.let { if (it.isOpen) return it }
        return SQLiteDatabase
            .openDatabase(databaseFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
            .also { database = it }
    }

    private fun queryLatestRecord(): Record? =
        database().rawQuery(LATEST_RECORD_SQL, null).use { cursor ->
            if (!cursor.moveToFirst()) return@use null

            val id = cursor.string("record_id")
            Record(
                id = id,
                name = cursor.stringOrNull("record_name") ?: "Untracked",
                status = recordStatusOf(cursor.string("record_status")),
                start = cursor.instant("record_start"),
                end = cursor.instantOrNull("record_end"),
                project = cursor.readProjectOrNull(),
                tags = queryTags(id),
            )
        }

    private fun queryTags(recordId: String): List<Tag> =
        database().rawQuery(RECORD_TAGS_SQL, arrayOf(recordId)).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        Tag(
                            id = cursor.getString(0),
                            name = cursor.getString(1),
                            colors = parseColors(cursor.getString(2)),
                        ),
                    )
                }
            }
        }

    private fun queryProjects(): List<Project> =
        database().rawQuery(PROJECTS_SQL, null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        Project(
                            id = cursor.string("id"),
                            name = cursor.string("name"),
                            colors = parseColors(cursor.stringOrNull("color")),
                            state = projectStateOf(cursor.string("state")),
                            completedDate = cursor.localDateOrNull("completed_date"),
                        ),
                    )
                }
            }
        }

    private fun Cursor.readProjectOrNull(): Project? {
        val id = stringOrNull("project_id") ?: return null
        return Project(
            id = id,
            name = string("project_name"),
            colors = parseColors(stringOrNull("project_color")),
            state = projectStateOf(string("project_state")),
        )
    }

    private fun parseColors(raw: String?): List<Colorscheme> {
        if (raw.isNullOrBlank()) return emptyList()
        val names =
            if (raw.trimStart().startsWith("[")) {
                val array = JSONArray(raw)
                List(array.length()) { array.getString(it) }
            } else {
                listOf(raw)
            }
        return names.mapNotNull { Colorscheme.from(it) }
    }
}

private fun escapeLike(raw: String) =
    raw
        .replace("""\""", """\\""")
        .replace("%", """\%""")
        .replace("_", """\_""")

private fun recordStatusOf(raw: String) = if (raw == "active") RecordStatus.Active else RecordStatus.Inactive

private fun projectStateOf(raw: String) = if (raw == "done") ProjectState.Done else ProjectState.Active

private fun Cursor.string(column: String): String = getString(getColumnIndexOrThrow(column))

private fun Cursor.stringOrNull(column: String): String? = getColumnIndexOrThrow(column).let { if (isNull(it)) null else getString(it) }

private fun Cursor.instant(column: String): Instant = Instant.ofEpochMilli(getLong(getColumnIndexOrThrow(column)))

private fun Cursor.instantOrNull(column: String): Instant? =
    getColumnIndexOrThrow(column).let { if (isNull(it)) null else Instant.ofEpochMilli(getLong(it)) }

private fun Cursor.localDateOrNull(column: String): LocalDate? =
    stringOrNull(column)?.let { raw -> runCatching { LocalDate.parse(raw) }.getOrNull() }
