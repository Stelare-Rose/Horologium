@file:Suppress("FunctionName")

package cc.starrytea.horologium.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cc.starrytea.horologium.ui.icons.Check
import cc.starrytea.horologium.ui.theme.Borders
import cc.starrytea.horologium.ui.theme.IconSize
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.ui.theme.Motion
import cc.starrytea.horologium.ui.theme.Radius
import cc.starrytea.horologium.ui.theme.Space
import cc.starrytea.horologium.ui.theme.floatShadow
import cc.starrytea.horologium.wrapper.Horologium.IndexStatus
import dev.chiksmedina.Solar
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@Composable
fun IndexPill(
    status: IndexStatus,
    modifier: Modifier = Modifier,
) {
    var shown by remember { mutableStateOf<IndexStatus?>(null) }

    LaunchedEffect(status) {
        when (status) {
            IndexStatus.Idle -> {}

            IndexStatus.Indexing -> {
                shown = status
            }

            is IndexStatus.Done -> {
                shown = status
                delay(2.seconds)
                shown = null
            }
        }
    }

    var last by remember { mutableStateOf<IndexStatus?>(null) }
    if (shown != null) last = shown

    AnimatedVisibility(
        visible = shown != null,
        enter =
            fadeIn(tween(Motion.base, easing = Motion.ease)) +
                slideInVertically(tween(Motion.base, easing = Motion.ease)) { -it / 2 },
        exit = fadeOut(tween(Motion.base, easing = Motion.ease)),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.s2),
            modifier =
                Modifier
                    .floatShadow(Magnolia.colors, Radius.shapeFull)
                    .background(Magnolia.colors.neutrals.cream, Radius.shapeFull)
                    .border(Borders.thin, Magnolia.colors.border, Radius.shapeFull)
                    .padding(horizontal = Space.s4, vertical = Space.s2),
        ) {
            when (val s = last) {
                is IndexStatus.Done -> {
                    AppIcon(
                        icon = Check,
                        contentDescription = null,
                        size = IconSize.sm,
                        tint = Magnolia.colors.success.full,
                    )
                    Text("Indexed in ${s.millis} ms", style = Magnolia.type.small)
                }

                else -> {
                    CircularProgressIndicator(
                        color = Magnolia.colors.accent.full,
                        trackColor = Magnolia.colors.accent.t15,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(IconSize.sm),
                    )
                    Text("Indexing…", style = Magnolia.type.small)
                }
            }
        }
    }
}
