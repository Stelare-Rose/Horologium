package cc.starrytea.horologium.wrapper

import android.content.Context
import android.os.Environment
import cc.starrytea.horologium.Native
import cc.starrytea.horologium.NativeActions
import cc.starrytea.horologium.data.DATABASE_NAME
import cc.starrytea.horologium.data.Store
import cc.starrytea.horologium.model.Project
import cc.starrytea.horologium.model.Tag
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private const val BASE_DIRECTORY = "Horologium"

object Horologium {
    sealed interface IndexStatus {
        data object Idle : IndexStatus

        data object Indexing : IndexStatus

        data class Done(
            val millis: Long,
        ) : IndexStatus
    }

    lateinit var basePath: String
        private set

    lateinit var deviceId: String
        private set

    private val initLock = Mutex()
    private val indexLock = Mutex()

    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready

    private val _index = MutableStateFlow<IndexStatus>(IndexStatus.Idle)
    val index: StateFlow<IndexStatus> = _index

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun clearError() {
        _error.value = null
    }

    suspend fun init(context: Context) {
        initLock.withLock {
            if (_ready.value) return

            basePath = File(Environment.getExternalStorageDirectory(), BASE_DIRECTORY).absolutePath
            deviceId = loadOrCreateDeviceId(context)
            val databasePath = context.getDatabasePath(DATABASE_NAME).absolutePath

            withContext(Dispatchers.IO) { Native.init(basePath, databasePath) }

            indexing { compileAll() }
            Store.init(context)
            _ready.value = true
        }
    }

    suspend fun refresh() {
        indexing { compileAll() }
        Store.refresh()
    }

    suspend fun start(
        name: String,
        tags: List<Tag> = emptyList(),
        project: Project? = null,
    ): Boolean =
        write {
            NativeActions.start(
                basePath,
                deviceId,
                name.trim(),
                tagsJson(tags),
                project?.let { projectJson(it) },
                null,
                null,
            )
        }

    suspend fun stop(name: String? = null): Boolean =
        write {
            NativeActions.stop(basePath, deviceId, name?.trim()?.takeIf { it.isNotEmpty() }, null, null)
        }

    private suspend fun write(action: () -> String): Boolean {
        try {
            withContext(Dispatchers.IO) { action() }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            _error.value = failure.message ?: failure.toString()
            return false
        }
        refresh()
        return true
    }

    private fun compileAll() {
        Native.compileProjects()
        Native.compileTags()
        Native.compileAllRecords()
    }

    private suspend fun <T> indexing(block: () -> T): T =
        indexLock.withLock {
            _index.value = IndexStatus.Indexing
            val start = System.nanoTime()
            try {
                withContext(Dispatchers.IO) { block() }
            } finally {
                _index.value = IndexStatus.Done(millis = (System.nanoTime() - start) / 1_000_000)
            }
        }
}

private fun tagsJson(tags: List<Tag>): String =
    JSONArray()
        .apply { tags.forEach { put(identityJson(it.id, it.name)) } }
        .toString()

private fun projectJson(project: Project): String = identityJson(project.id, project.name).toString()

private fun identityJson(
    id: String,
    name: String,
): JSONObject =
    JSONObject()
        .put("id", id)
        .put("name", name)
