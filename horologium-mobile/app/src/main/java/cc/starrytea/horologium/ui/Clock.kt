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

fun formatDuration(millis: Long): String {
    val minutes = millis / 60_000
    val hours = minutes / 60
    return when {
        hours > 0 && minutes % 60 > 0 -> "${hours}h ${minutes % 60}m"
        hours > 0 -> "${hours}h"
        minutes > 0 -> "${minutes}m"
        else -> "—"
    }
}

fun formatElapsed(duration: Duration): String {
    val seconds = duration.seconds.coerceAtLeast(0)
    return "%d:%02d:%02d".format(seconds / 3600, (seconds % 3600) / 60, seconds % 60)
}
