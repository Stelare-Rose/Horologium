package cc.starrytea.horologium.data

import android.content.Context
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
import java.io.File
import java.time.Instant

object Store {
    private lateinit var dbFile: File
    private var db: SQLiteDatabase? = null

    private val _active = MutableStateFlow<Record?>(null)
    val active: StateFlow<Record?> = _active

    fun init(context: Context) {
        dbFile = context.getDatabasePath("main.db")
    }

    @Synchronized
    private fun db(): SQLiteDatabase {
        db?.let { if (it.isOpen) return it }
        return SQLiteDatabase
            .openDatabase(dbFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
            .also { db = it }
    }

    suspend fun refresh() =
        withContext(Dispatchers.IO) {
            _active.value = queryActive()
        }

    private fun queryActive(): Record? {
        val sql =
            """
            SELECT r.id, r.name, r.status, r.start, r."end",
                   p.id, p.name, p.color, p.state, p.completed_date
            FROM Records r
            LEFT JOIN Projects p ON p.id = r.project
            ORDER BY r.start DESC
            LIMIT 1
            """.trimIndent()

        return db().rawQuery(sql, null).use { c ->
            if (!c.moveToFirst()) return@use null

            val id = c.getString(0)

            val project =
                if (c.isNull(5)) {
                    null
                } else {
                    Project(
                        id = c.getString(5),
                        name = c.getString(6),
                        colors = parseColors(c.getString(7)),
                        state = if (c.getString(8) == "done") ProjectState.Done else ProjectState.Active,
                    )
                }

            Record(
                id = id,
                name = c.getString(1),
                status = if (c.getString(2) == "active") RecordStatus.Active else RecordStatus.Inactive,
                start = Instant.ofEpochMilli(c.getLong(3)),
                end = if (c.isNull(4)) null else Instant.ofEpochMilli(c.getLong(4)),
                project = project,
                tags = queryTags(id),
            )
        }
    }

    private fun queryTags(recordId: String): List<Tag> {
        val sql =
            """
            SELECT t.id, t.name, t.color
            FROM RecordsTags rt
            JOIN Tags t ON t.id = rt.tag_id
            WHERE rt.record_id = ?
            ORDER BY rt.position
            """.trimIndent()

        return db().rawQuery(sql, arrayOf(recordId)).use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(Tag(id = c.getString(0), name = c.getString(1), colors = parseColors(c.getString(2))))
                }
            }
        }
    }

    private fun parseColors(raw: String?): List<Colorscheme> {
        if (raw.isNullOrBlank()) return emptyList()
        val names =
            if (raw.trimStart().startsWith("[")) {
                val array = org.json.JSONArray(raw)
                List(array.length()) { array.getString(it) }
            } else {
                listOf(raw)
            }
        return names.mapNotNull { Colorscheme.from(it) }
    }

    suspend fun recordCount(): Int =
        withContext(Dispatchers.IO) {
            db().rawQuery("SELECT COUNT(*) FROM records", null).use {
                it.moveToFirst()
                it.getInt(0)
            }
        }

    fun close() {
        db?.close()
        db = null
    }
}
