package cc.starrytea.horologium.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Check: ImageVector
    get() {
        val current = _check
        if (current != null) return current

        return ImageVector
            .Builder(
                name = "cc.starrytea.horologium.ui.icons.check",
                defaultWidth = 24.0.dp,
                defaultHeight = 24.0.dp,
                viewportWidth = 24.0f,
                viewportHeight = 24.0f,
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF000000)),
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                    strokeLineWidth = 1.5f,
                ) {
                    moveTo(x = 5.0f, y = 13.0f)
                    lineTo(x = 9.0f, y = 17.0f)
                    lineTo(x = 19.0f, y = 7.0f)
                }
            }.build()
            .also { _check = it }
    }

@Suppress("ObjectPropertyName")
private var _check: ImageVector? = null
