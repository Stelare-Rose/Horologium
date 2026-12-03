package cc.starrytea.horologium.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Clock: ImageVector
    get() {
        val current = _clock
        if (current != null) return current

        return ImageVector
            .Builder(
                name = "cc.starrytea.horologium.ui.icons.clock",
                defaultWidth = 1.0.dp,
                defaultHeight = 1.0.dp,
                viewportWidth = 24.0f,
                viewportHeight = 24.0f,
            ).apply {
                path {
                    moveTo(x = 0.0f, y = 0.0f)
                    horizontalLineToRelative(dx = 24.0f)
                    verticalLineToRelative(dy = 24.0f)
                    horizontalLineTo(x = 0.0f)
                    close()
                }
                path(
                    stroke = SolidColor(Color(0xFF000000)),
                    strokeLineCap = StrokeCap.Round,
                    strokeLineWidth = 1.5f,
                ) {
                    moveTo(x = 12.0f, y = 12.0f)
                    moveToRelative(dx = -10.0f, dy = 0.0f)
                    arcToRelative(
                        a = 10.0f,
                        b = 10.0f,
                        theta = 0.0f,
                        isMoreThanHalf = true,
                        isPositiveArc = true,
                        dx1 = 20.0f,
                        dy1 = 0.0f,
                    )
                    arcToRelative(
                        a = 10.0f,
                        b = 10.0f,
                        theta = 0.0f,
                        isMoreThanHalf = true,
                        isPositiveArc = true,
                        dx1 = -20.0f,
                        dy1 = 0.0f,
                    )
                    close()
                }
                path(
                    stroke = SolidColor(Color(0xFF000000)),
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                    strokeLineWidth = 1.5f,
                ) {
                    moveTo(x = 12.0f, y = 8.0f)
                    verticalLineTo(y = 12.0f)
                    lineTo(x = 14.5f, y = 14.5f)
                }
            }.build()
            .also { _clock = it }
    }

@Suppress("ObjectPropertyName")
private var _clock: ImageVector? = null
