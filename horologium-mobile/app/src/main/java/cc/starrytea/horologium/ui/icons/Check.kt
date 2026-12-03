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
        val current = _myIcon
        if (current != null) return current

        return ImageVector
            .Builder(
                name = "com.example.theme.AppTheme.MyIcon",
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
                // M5 13 L9 17 L19 7
                path(
                    stroke = SolidColor(Color(0xFF000000)),
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                    strokeLineWidth = 1.5f,
                ) {
                    // M 5 13
                    moveTo(x = 5.0f, y = 13.0f)
                    // L 9 17
                    lineTo(x = 9.0f, y = 17.0f)
                    // L 19 7
                    lineTo(x = 19.0f, y = 7.0f)
                }
            }.build()
            .also { _myIcon = it }
    }

@Suppress("ObjectPropertyName")
private var _myIcon: ImageVector? = null
