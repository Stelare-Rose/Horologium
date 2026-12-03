package cc.starrytea.horologium.model

import androidx.compose.ui.graphics.Color
import cc.starrytea.horologium.ui.theme.Hues

enum class Colorscheme(
    val color: Color,
) {
    Strawberry(Hues.Strawberry),
    Orange(Hues.Orange),
    Lemon(Hues.Lemon),
    Leaf(Hues.Leaf),
    Mint(Hues.Mint),
    Sky(Hues.Sky),
    Blueberry(Hues.Blueberry),
    Grape(Hues.Grape),
    Plum(Hues.Plum),
    Lavender(Hues.Lavender),
    Lilac(Hues.Lilac),
    Pink(Hues.Pink),
    ;

    companion object {
        fun from(name: String): Colorscheme? = entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
    }
}

interface Colored {
    val colors: List<Colorscheme>
}

fun Colored.color(fallback: Color): Color = colors.firstOrNull()?.color ?: fallback
