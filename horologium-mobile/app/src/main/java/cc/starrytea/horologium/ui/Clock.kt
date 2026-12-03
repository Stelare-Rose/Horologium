package cc.starrytea.horologium.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant
import kotlin.time.Duration.Companion.milliseconds

val LocalNow = compositionLocalOf { Instant.now() }

@Composable
fun ProvideClock(content: @Composable () -> Unit) {
    val now by produceState(initialValue = Instant.now()) {
        while (true) {
            val tick = Instant.now()
            value = tick
            delay((1000 - tick.toEpochMilli() % 1000).milliseconds)
        }
    }
    CompositionLocalProvider(LocalNow provides now, content = content)
}

@Composable
fun elapsedSince(start: Instant): String = formatElapsed(Duration.between(start, LocalNow.current))

fun formatElapsed(duration: Duration): String {
    val seconds = duration.seconds.coerceAtLeast(0)
    return "%d:%02d:%02d".format(seconds / 3600, (seconds % 3600) / 60, seconds % 60)
}
