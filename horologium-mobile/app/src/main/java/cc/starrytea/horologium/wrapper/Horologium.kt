package cc.starrytea.horologium.wrapper

import android.content.Context
import android.os.Environment
import cc.starrytea.horologium.Native
import cc.starrytea.horologium.data.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

object Horologium {
    sealed interface IndexStatus {
        data object Idle : IndexStatus

        data object Indexing : IndexStatus

        data class Done(
            val millis: Long,
        ) : IndexStatus
    }

    private lateinit var basePath: String
    private lateinit var deviceId: String
    private val running = MutableStateFlow(0)
    private val _index = MutableStateFlow<IndexStatus>(IndexStatus.Idle)
    val index: StateFlow<IndexStatus> = _index

    private val initLock = Mutex()
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready

    private suspend fun <T> tracked(block: () -> T): T {
        running.update { it + 1 }
        _index.value = IndexStatus.Indexing
        var workMs = 0L
        try {
            return withContext(Dispatchers.IO) {
                val start = System.nanoTime()
                try {
                    block()
                } finally {
                    workMs = (System.nanoTime() - start) / 1_000_000
                }
            }
        } finally {
            val left = running.updateAndGet { it - 1 }
            if (left == 0) {
                _index.value = IndexStatus.Done(workMs)
            }
        }
    }

    suspend fun init(
        context: Context,
        deviceId: String,
    ) {
        initLock.withLock {
            if (_ready.value) return

            val base = File(Environment.getExternalStorageDirectory(), "Horologium").absolutePath
            val dbPath = context.getDatabasePath("main.db").absolutePath

            withContext(Dispatchers.IO) { Native.init(base, dbPath) }

            tracked {
                Native.compileProjects()
                Native.compileTags()
                Native.compileAllRecords()
            }

            basePath = base
            this.deviceId = deviceId
            Store.init(context)
            _ready.value = true
        }
    }

    suspend fun refresh(context: Context) {
        tracked {
            Native.compileProjects()
            Native.compileTags()
            Native.compileAllRecords()
        }
        Store.init(context)
        Store.refresh()
    }

    fun start(name: String): String = Native.start(basePath, deviceId, name)
}
