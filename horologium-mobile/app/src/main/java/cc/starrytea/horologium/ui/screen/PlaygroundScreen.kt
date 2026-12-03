@file:Suppress("FunctionName")

package cc.starrytea.horologium.ui.screen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import cc.starrytea.horologium.ui.LocalNow
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.ui.theme.Radius
import cc.starrytea.horologium.ui.theme.Space
import cc.starrytea.horologium.ui.theme.thinBorder
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@Composable
fun PlaygroundScreen(modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Space.s4),
        verticalArrangement = Arrangement.spacedBy(Space.s4),
    ) {
        Panel("A · remember keeps state alive") { RememberDemo() }
        Panel("B · what counts as a recomposition scope") { ScopeDemo() }
        Panel("C · skipping depends on parameters") { SkippingDemo() }
        Panel("D · LaunchedEffect keys") { EffectDemo() }
        Panel("E · reading state in the draw phase") { PhaseDemo() }
        Panel("F · CompositionLocal that changes every second") { ClockDemo() }
    }
}

@Composable
private fun recompositions(): Int {
    val count = remember { intArrayOf(0) }
    count[0]++
    return count[0]
}

@Composable
private fun Panel(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        shape = Radius.shapeMd,
        colors =
            CardDefaults.cardColors(
                containerColor = Magnolia.colors.neutrals.foam,
                contentColor = Magnolia.colors.neutrals.text,
            ),
        border = thinBorder(),
    ) {
        Column(
            modifier = Modifier.padding(Space.s4),
            verticalArrangement = Arrangement.spacedBy(Space.s2),
        ) {
            Text(title, style = Magnolia.type.caption, color = Magnolia.colors.textSubtle)
            content()
        }
    }
}

@Composable
private fun Readout(text: String) {
    Text(text, style = Magnolia.type.mono)
}

@Composable
@Suppress("UnrememberedMutableState")
private fun RememberDemo() {
    var remembered by remember { mutableStateOf(0) }
    var forgotten by mutableStateOf(0)

    Readout("passes          = ${recompositions()}")
    Readout("remembered      = $remembered")
    Readout("not remembered  = $forgotten")
    Row(horizontalArrangement = Arrangement.spacedBy(Space.s2)) {
        Button(onClick = { remembered++ }) { Text("remembered++") }
        Button(onClick = { forgotten++ }) { Text("forgotten++") }
    }
}

@Composable
private fun ScopeDemo() {
    var tick by remember { mutableStateOf(0) }

    Readout("this function   = ${recompositions()}   (tick = $tick)")
    Column {
        Readout("inline Column   = ${recompositions()}")
    }
    ExtractedChild()
    Button(onClick = { tick++ }) { Text("tick++") }
}

@Composable
private fun ExtractedChild() {
    Readout("extracted child = ${recompositions()}")
}

private data class Thing(
    val name: String,
    val n: Int,
)

@Composable
private fun SkippingDemo() {
    var thing by remember { mutableStateOf(Thing(name = "unchanging", n = 0)) }

    Readout("this function   = ${recompositions()}")
    WholeObject(thing)
    JustTheName(thing.name)
    Button(onClick = { thing = thing.copy(n = thing.n + 1) }) { Text("change n only") }
}

@Composable
private fun WholeObject(thing: Thing) {
    Readout("takes Thing     = ${recompositions()}   (n = ${thing.n})")
}

@Composable
private fun JustTheName(name: String) {
    Readout("takes String    = ${recompositions()}   ($name)")
}

@Composable
private fun EffectDemo() {
    var key by remember { mutableStateOf(0) }
    var unrelated by remember { mutableStateOf(0) }
    var seconds by remember { mutableStateOf(0) }

    LaunchedEffect(key) {
        seconds = 0
        while (true) {
            delay(1.seconds)
            seconds++
        }
    }

    Readout("effect key      = $key")
    Readout("seconds running = $seconds")
    Readout("unrelated state = $unrelated")
    Row(horizontalArrangement = Arrangement.spacedBy(Space.s2)) {
        Button(onClick = { key++ }) { Text("change key") }
        Button(onClick = { unrelated++ }) { Text("recompose only") }
    }
}

@Composable
private fun PhaseDemo() {
    val transition = rememberInfiniteTransition(label = "bar")
    val phase =
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = 1800, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
            label = "phase",
        )
    val accent = Magnolia.colors.accent.full

    Readout("passes          = ${recompositions()}")
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(Space.s5)
                .clip(Radius.shapeSm)
                .background(Magnolia.colors.accent.t15)
                .drawBehind {
                    drawRect(color = accent, size = Size(size.width * phase.value, size.height))
                },
    )
}

@Composable
private fun ClockDemo() {
    Readout("this function   = ${recompositions()}")
    TickingChild()
}

@Composable
private fun TickingChild() {
    Readout("ticking child   = ${recompositions()}   (${LocalNow.current.epochSecond})")
}
