package cc.starrytea.horologium.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object Space {
    val s1 = 4.dp
    val s2 = 8.dp
    val s3 = 12.dp
    val s4 = 16.dp
    val s5 = 24.dp
    val s6 = 32.dp
    val s7 = 48.dp
    val s8 = 64.dp
}

object Radius {
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val shapeSm: Shape = RoundedCornerShape(sm)
    val shapeMd: Shape = RoundedCornerShape(md)
    val shapeLg: Shape = RoundedCornerShape(lg)
    val shapeFull: Shape = RoundedCornerShape(percent = 50)
}

object Borders {
    val thin = 1.dp
    val thick = 2.dp
}

object Motion {
    const val fast = 150
    const val base = 250
    val ease = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}

object IconSize {
    val sm = 16.dp
    val md = 20.dp
    const val stroke = 1.5f
}

val MaxMeasure: Dp = 640.dp
