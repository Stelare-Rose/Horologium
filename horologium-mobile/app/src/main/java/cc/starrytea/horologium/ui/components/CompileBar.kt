@file:Suppress("FunctionName")

package cc.starrytea.horologium.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.ui.theme.Motion

@Composable
fun CompileBar(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(Motion.base, easing = Motion.ease)),
        exit = fadeOut(tween(Motion.base, easing = Motion.ease)),
        modifier = modifier,
    ) {
        LinearProgressIndicator(
            color = Magnolia.colors.accent.full,
            trackColor = Magnolia.colors.accent.t15,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(3.dp),
        )
    }
}
