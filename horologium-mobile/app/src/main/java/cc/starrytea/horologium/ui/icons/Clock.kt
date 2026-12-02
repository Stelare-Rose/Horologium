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
        val current = _myIcon
        if (current != null) return current

        return ImageVector
            .Builder(
                name = "cc.starrytea.horologium.ui.icons.clock",
                defaultWidth = 1.0.dp,
                defaultHeight = 1.0.dp,
                viewportWidth = 24.0f,
                viewportHeight = 24.0f,
            ).apply {
                // M0 0 h24 v24 H0z
                path {
                    // M 0 0
                    moveTo(x = 0.0f, y = 0.0f)
                    // h 24
                    horizontalLineToRelative(dx = 24.0f)
                    // v 24
                    verticalLineToRelative(dy = 24.0f)
                    // H 0z
                    horizontalLineTo(x = 0.0f)
                    close()
                }
                // <circle cx="12" cy="12" radius="10" fill="none" stroke="#FF000000" stroke-width="1.5" stroke-line-cap="round" />
                path(
                    stroke = SolidColor(Color(0xFF000000)),
                    strokeLineCap = StrokeCap.Round,
                    strokeLineWidth = 1.5f,
                ) {
                    // M 12 12
                    moveTo(x = 12.0f, y = 12.0f)
                    // m -10 0
                    moveToRelative(dx = -10.0f, dy = 0.0f)
                    // a 10 10 0 1 1 20 0
                    arcToRelative(
                        a = 10.0f,
                        b = 10.0f,
                        theta = 0.0f,
                        isMoreThanHalf = true,
                        isPositiveArc = true,
                        dx1 = 20.0f,
                        dy1 = 0.0f,
                    )
                    // a 10 10 0 1 1 -20 0z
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
                // M12 8 V12 L14.5 14.5
                path(
                    stroke = SolidColor(Color(0xFF000000)),
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                    strokeLineWidth = 1.5f,
                ) {
                    // M 12 8
                    moveTo(x = 12.0f, y = 8.0f)
                    // V 12
                    verticalLineTo(y = 12.0f)
                    // L 14.5 14.5
                    lineTo(x = 14.5f, y = 14.5f)
                }
            }.build()
            .also { _myIcon = it }
    }

@Suppress("ObjectPropertyName")
private var _myIcon: ImageVector? = null
