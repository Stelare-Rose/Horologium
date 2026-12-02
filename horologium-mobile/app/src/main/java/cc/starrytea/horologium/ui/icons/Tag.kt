package cc.starrytea.horologium.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Tag: ImageVector
    get() {
        val current = _myIcon
        if (current != null) return current

        return ImageVector
            .Builder(
                name = "cc.starrytea.horologium.ui.icons.tag",
                defaultWidth = 24.0.dp,
                defaultHeight = 24.0.dp,
                viewportWidth = 24.0f,
                viewportHeight = 24.0f,
            ).apply {
                // M2.85574 7.39057 L2.57231 8.61875 C2.08083 10.7485 1.83509 11.8134 2.12264 12.816 C2.41018 13.8186 3.18295 14.5914 4.72848 16.1369 L6.55812 17.9665 C9.24711 20.6555 10.5916 22 12.2623 22 C13.933 22 15.2775 20.6555 17.9665 17.9665 C20.6555 15.2775 22 13.933 22 12.2623 C22 10.5916 20.6555 9.24711 17.9665 6.55812 L16.1369 4.72848 C14.5914 3.18295 13.8186 2.41018 12.816 2.12264 C11.8134 1.83509 10.7485 2.08083 8.61875 2.57231 L7.39057 2.85574 C5.59881 3.26922 4.70292 3.47597 4.08944 4.08944 C3.47597 4.70292 3.26922 5.59881 2.85574 7.39057Z
                path(
                    stroke = SolidColor(Color(0xFF000000)),
                    strokeLineCap = StrokeCap.Round,
                    strokeLineWidth = 1.5f,
                ) {
                    // M 2.85574 7.39057
                    moveTo(x = 2.85574f, y = 7.39057f)
                    // L 2.57231 8.61875
                    lineTo(x = 2.57231f, y = 8.61875f)
                    // C 2.08083 10.7485 1.83509 11.8134 2.12264 12.816
                    curveTo(
                        x1 = 2.08083f,
                        y1 = 10.7485f,
                        x2 = 1.83509f,
                        y2 = 11.8134f,
                        x3 = 2.12264f,
                        y3 = 12.816f,
                    )
                    // C 2.41018 13.8186 3.18295 14.5914 4.72848 16.1369
                    curveTo(
                        x1 = 2.41018f,
                        y1 = 13.8186f,
                        x2 = 3.18295f,
                        y2 = 14.5914f,
                        x3 = 4.72848f,
                        y3 = 16.1369f,
                    )
                    // L 6.55812 17.9665
                    lineTo(x = 6.55812f, y = 17.9665f)
                    // C 9.24711 20.6555 10.5916 22 12.2623 22
                    curveTo(
                        x1 = 9.24711f,
                        y1 = 20.6555f,
                        x2 = 10.5916f,
                        y2 = 22.0f,
                        x3 = 12.2623f,
                        y3 = 22.0f,
                    )
                    // C 13.933 22 15.2775 20.6555 17.9665 17.9665
                    curveTo(
                        x1 = 13.933f,
                        y1 = 22.0f,
                        x2 = 15.2775f,
                        y2 = 20.6555f,
                        x3 = 17.9665f,
                        y3 = 17.9665f,
                    )
                    // C 20.6555 15.2775 22 13.933 22 12.2623
                    curveTo(
                        x1 = 20.6555f,
                        y1 = 15.2775f,
                        x2 = 22.0f,
                        y2 = 13.933f,
                        x3 = 22.0f,
                        y3 = 12.2623f,
                    )
                    // C 22 10.5916 20.6555 9.24711 17.9665 6.55812
                    curveTo(
                        x1 = 22.0f,
                        y1 = 10.5916f,
                        x2 = 20.6555f,
                        y2 = 9.24711f,
                        x3 = 17.9665f,
                        y3 = 6.55812f,
                    )
                    // L 16.1369 4.72848
                    lineTo(x = 16.1369f, y = 4.72848f)
                    // C 14.5914 3.18295 13.8186 2.41018 12.816 2.12264
                    curveTo(
                        x1 = 14.5914f,
                        y1 = 3.18295f,
                        x2 = 13.8186f,
                        y2 = 2.41018f,
                        x3 = 12.816f,
                        y3 = 2.12264f,
                    )
                    // C 11.8134 1.83509 10.7485 2.08083 8.61875 2.57231
                    curveTo(
                        x1 = 11.8134f,
                        y1 = 1.83509f,
                        x2 = 10.7485f,
                        y2 = 2.08083f,
                        x3 = 8.61875f,
                        y3 = 2.57231f,
                    )
                    // L 7.39057 2.85574
                    lineTo(x = 7.39057f, y = 2.85574f)
                    // C 5.59881 3.26922 4.70292 3.47597 4.08944 4.08944
                    curveTo(
                        x1 = 5.59881f,
                        y1 = 3.26922f,
                        x2 = 4.70292f,
                        y2 = 3.47597f,
                        x3 = 4.08944f,
                        y3 = 4.08944f,
                    )
                    // C 3.47597 4.70292 3.26922 5.59881 2.85574 7.39057z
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
                // <circle cx="8.60675" cy="8.87903" radius="2" fill="none" stroke="#FF000000" stroke-width="1.5" stroke-line-cap="round" />
                path(
                    stroke = SolidColor(Color(0xFF000000)),
                    strokeLineCap = StrokeCap.Round,
                    strokeLineWidth = 1.5f,
                ) {
                    // M 8.60675 8.87903
                    moveTo(x = 8.60675f, y = 8.87903f)
                    // m -2 0
                    moveToRelative(dx = -2.0f, dy = 0.0f)
                    // a 2 2 0 1 1 4 0
                    arcToRelative(
                        a = 2.0f,
                        b = 2.0f,
                        theta = 0.0f,
                        isMoreThanHalf = true,
                        isPositiveArc = true,
                        dx1 = 4.0f,
                        dy1 = 0.0f,
                    )
                    // a 2 2 0 1 1 -4 0z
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
                // M11.5413 18.4998 L18.5203 11.5205
                path(
                    stroke = SolidColor(Color(0xFF000000)),
                    strokeLineCap = StrokeCap.Round,
                    strokeLineWidth = 1.5f,
                ) {
                    // M 11.5413 18.4998
                    moveTo(x = 11.5413f, y = 18.4998f)
                    // L 18.5203 11.5205
                    lineTo(x = 18.5203f, y = 11.5205f)
                }
            }.build()
            .also { _myIcon = it }
    }

@Suppress("ObjectPropertyName")
private var _myIcon: ImageVector? = null
