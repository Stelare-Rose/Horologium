package cc.starrytea.horologium.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Tag: ImageVector
    get() {
        val current = _tag
        if (current != null) return current

        return ImageVector
            .Builder(
                name = "cc.starrytea.horologium.ui.icons.tag",
                defaultWidth = 24.0.dp,
                defaultHeight = 24.0.dp,
                viewportWidth = 24.0f,
                viewportHeight = 24.0f,
            ).apply {
                path(
                    stroke = SolidColor(Color(0xFF000000)),
                    strokeLineCap = StrokeCap.Round,
                    strokeLineWidth = 1.5f,
                ) {
                    moveTo(x = 2.85574f, y = 7.39057f)
                    lineTo(x = 2.57231f, y = 8.61875f)
                    curveTo(
                        x1 = 2.08083f,
                        y1 = 10.7485f,
                        x2 = 1.83509f,
                        y2 = 11.8134f,
                        x3 = 2.12264f,
                        y3 = 12.816f,
                    )
                    curveTo(
                        x1 = 2.41018f,
                        y1 = 13.8186f,
                        x2 = 3.18295f,
                        y2 = 14.5914f,
                        x3 = 4.72848f,
                        y3 = 16.1369f,
                    )
                    lineTo(x = 6.55812f, y = 17.9665f)
                    curveTo(
                        x1 = 9.24711f,
                        y1 = 20.6555f,
                        x2 = 10.5916f,
                        y2 = 22.0f,
                        x3 = 12.2623f,
                        y3 = 22.0f,
                    )
                    curveTo(
                        x1 = 13.933f,
                        y1 = 22.0f,
                        x2 = 15.2775f,
                        y2 = 20.6555f,
                        x3 = 17.9665f,
                        y3 = 17.9665f,
                    )
                    curveTo(
                        x1 = 20.6555f,
                        y1 = 15.2775f,
                        x2 = 22.0f,
                        y2 = 13.933f,
                        x3 = 22.0f,
                        y3 = 12.2623f,
                    )
                    curveTo(
                        x1 = 22.0f,
                        y1 = 10.5916f,
                        x2 = 20.6555f,
                        y2 = 9.24711f,
                        x3 = 17.9665f,
                        y3 = 6.55812f,
                    )
                    lineTo(x = 16.1369f, y = 4.72848f)
                    curveTo(
                        x1 = 14.5914f,
                        y1 = 3.18295f,
                        x2 = 13.8186f,
                        y2 = 2.41018f,
                        x3 = 12.816f,
                        y3 = 2.12264f,
                    )
                    curveTo(
                        x1 = 11.8134f,
                        y1 = 1.83509f,
                        x2 = 10.7485f,
                        y2 = 2.08083f,
                        x3 = 8.61875f,
                        y3 = 2.57231f,
                    )
                    lineTo(x = 7.39057f, y = 2.85574f)
                    curveTo(
                        x1 = 5.59881f,
                        y1 = 3.26922f,
                        x2 = 4.70292f,
                        y2 = 3.47597f,
                        x3 = 4.08944f,
                        y3 = 4.08944f,
                    )
                    curveTo(
                        x1 = 3.47597f,
                        y1 = 4.70292f,
                        x2 = 3.26922f,
                        y2 = 5.59881f,
                        x3 = 2.85574f,
                        y3 = 7.39057f,
                    )
                    close()
                }
                path(
                    stroke = SolidColor(Color(0xFF000000)),
                    strokeLineCap = StrokeCap.Round,
                    strokeLineWidth = 1.5f,
                ) {
                    moveTo(x = 8.60675f, y = 8.87903f)
                    moveToRelative(dx = -2.0f, dy = 0.0f)
                    arcToRelative(
                        a = 2.0f,
                        b = 2.0f,
                        theta = 0.0f,
                        isMoreThanHalf = true,
                        isPositiveArc = true,
                        dx1 = 4.0f,
                        dy1 = 0.0f,
                    )
                    arcToRelative(
                        a = 2.0f,
                        b = 2.0f,
                        theta = 0.0f,
                        isMoreThanHalf = true,
                        isPositiveArc = true,
                        dx1 = -4.0f,
                        dy1 = 0.0f,
                    )
                    close()
                }
                path(
                    stroke = SolidColor(Color(0xFF000000)),
                    strokeLineCap = StrokeCap.Round,
                    strokeLineWidth = 1.5f,
                ) {
                    moveTo(x = 11.5413f, y = 18.4998f)
                    lineTo(x = 18.5203f, y = 11.5205f)
                }
            }.build()
            .also { _tag = it }
    }

@Suppress("ObjectPropertyName")
private var _tag: ImageVector? = null
