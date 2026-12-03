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
import java.time.Instant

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

object Store {
    private lateinit var databaseFile: File
    private var database: SQLiteDatabase? = null

    private val _active = MutableStateFlow<Record?>(null)
    val active: StateFlow<Record?> = _active

    fun init(context: Context) {
        databaseFile = context.getDatabasePath(DATABASE_NAME)
    }

    suspend fun refresh() =
        withContext(Dispatchers.IO) {
            _active.value = queryLatestRecord()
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

private fun recordStatusOf(raw: String) = if (raw == "active") RecordStatus.Active else RecordStatus.Inactive

private fun projectStateOf(raw: String) = if (raw == "done") ProjectState.Done else ProjectState.Active

private fun Cursor.string(column: String): String = getString(getColumnIndexOrThrow(column))

private fun Cursor.stringOrNull(column: String): String? = getColumnIndexOrThrow(column).let { if (isNull(it)) null else getString(it) }

private fun Cursor.instant(column: String): Instant = Instant.ofEpochMilli(getLong(getColumnIndexOrThrow(column)))

private fun Cursor.instantOrNull(column: String): Instant? =
    getColumnIndexOrThrow(column).let { if (isNull(it)) null else Instant.ofEpochMilli(getLong(it)) }
