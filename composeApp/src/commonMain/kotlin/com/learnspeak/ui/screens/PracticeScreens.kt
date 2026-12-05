package com.learnspeak.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.learnspeak.practice.Machine
import com.learnspeak.practice.PracticeLevel
import com.learnspeak.practice.PracticePhase
import com.learnspeak.practice.PracticeState
import com.learnspeak.ui.HebrewStrings
import com.learnspeak.ui.LocalStrings
import com.learnspeak.ui.components.BouncyCard
import com.learnspeak.ui.components.Celebration
import com.learnspeak.ui.components.HebrewText
import com.learnspeak.ui.components.HoldToOpenButton
import com.learnspeak.ui.components.KidScaffold
import com.learnspeak.ui.components.Mascot
import com.learnspeak.ui.components.Rtl
import com.learnspeak.ui.components.RoundComplete
import com.learnspeak.ui.components.StarBadge
import com.learnspeak.ui.machines.MachineColors
import com.learnspeak.ui.machines.MachineView
import com.learnspeak.ui.machines.craneHookCenter
import com.learnspeak.ui.machines.drawCrane
import com.learnspeak.ui.machines.drawDumpTruck
import com.learnspeak.ui.machines.drawTractor
import com.learnspeak.ui.theme.KidColors
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val SiteSky = Brush.verticalGradient(listOf(Color(0xFFCDEBFF), Color(0xFFEFF8FF)))
private val Dirt = Color(0xFFD9B38C)

/** Calm construction-site backdrop: sky, distant hills, dirt ground. */
@Composable
private fun SiteBackground(groundFrom: Float = 0.78f) {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(SiteSky)
        val g = size.height * groundFrom
        drawOval(Color(0xFFB8E0A8), Offset(-size.width * 0.2f, g - size.height * 0.1f), Size(size.width * 0.8f, size.height * 0.25f))
        drawOval(Color(0xFFA8D898), Offset(size.width * 0.45f, g - size.height * 0.08f), Size(size.width * 0.8f, size.height * 0.22f))
        drawRect(Dirt, Offset(0f, g), Size(size.width, size.height - g))
        // a few traffic cones
        for (i in 0..2) {
            val x = size.width * (0.15f + i * 0.33f)
            val y = size.height - 10f
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(x, y - 34f); lineTo(x + 12f, y); lineTo(x - 12f, y); close()
            }
            drawPath(path, Color(0xFFFF8A3D))
            drawRect(Color.White, Offset(x - 7f, y - 18f), Size(14f, 5f))
        }
    }
}

// ---------------------------------------------------------------- Home

/** Toddler home: four huge machine pictures, no reading needed. */
@Composable
fun ConstructionHomeScreen(
    stars: Int,
    onLevel: (PracticeLevel) -> Unit,
    onFreePlay: () -> Unit,
    onStickers: () -> Unit,
    onParentZone: () -> Unit,
) {
    val s = LocalStrings.current
    val t = rememberInfiniteTransition()
    val idle by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing)))
    Box(Modifier.fillMaxSize()) {
        SiteBackground(groundFrom = 0.9f)
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Mascot(size = 54)
                Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(s.constructionSite, style = MaterialTheme.typography.headlineSmall, color = KidColors.Ink)
                    Text(s.constructionSub, style = MaterialTheme.typography.titleSmall, color = KidColors.Ink)
                }
                StarBadge(stars)
            }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModeTile(Machine.CRANE, swing(idle), s.syllableEngine, KidColors.Sunshine, Modifier.weight(1f)) { onLevel(PracticeLevel.SYLLABLES) }
                ModeTile(Machine.DUMP_TRUCK, swing(idle) * 0.6f, s.littleWords, KidColors.Coral, Modifier.weight(1f)) { onLevel(PracticeLevel.SHORT_WORDS) }
            }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModeTile(Machine.TRACTOR, idle, s.bigWords, KidColors.Leaf, Modifier.weight(1f)) { onLevel(PracticeLevel.BIG_WORDS) }
                ModeTile(Machine.EXCAVATOR, swing(idle), s.freePlay, KidColors.Ocean, Modifier.weight(1f), onFreePlay)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                BouncyCard(KidColors.Sunshine, onStickers, Modifier.size(64.dp), CircleShape) { Text("🌟", fontSize = 30.sp) }
                Spacer(Modifier.weight(1f))
                HoldToOpenButton(label = s.parentZone, onOpen = onParentZone)
            }
        }
    }
}

private fun swing(t: Float) = if (t < 0.5f) t * 2 else (1 - t) * 2

@Composable
private fun ModeTile(machine: Machine, action: Float, label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    BouncyCard(color.copy(alpha = 0.9f), onClick, modifier.fillMaxSize()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(10.dp)) {
            MachineView(machine, action, Modifier.fillMaxWidth(), crateLabel = if (machine == Machine.CRANE) "" else null)
            Text(label, style = MaterialTheme.typography.titleSmall, color = Color.White)
        }
    }
}

// ---------------------------------------------------------------- Practice

@Composable
fun PracticeScreen(level: PracticeLevel, stars: Int, onBack: () -> Unit) {
    val s = LocalStrings.current
    val vm = koinViewModel<PracticeViewModel>(key = "practice-$level") { parametersOf(level) }
    val state by vm.state.collectAsStateWithLifecycle()
    val title = when (level) {
        PracticeLevel.SYLLABLES -> s.syllableEngine
        PracticeLevel.SHORT_WORDS -> s.littleWords
        PracticeLevel.BIG_WORDS -> s.bigWords
    }
    KidScaffold(title, stars, onBack, background = Color(0xFFEFF8FF), holdToExit = true) {
        Column(Modifier.fillMaxSize()) {
            RoundDots(state.turnsDone, state.totalTurns)
            TargetCard(state, onTap = vm::replay)
            ClosenessBar(state)
            // The whole scene is one big tap target.
            Box(
                Modifier.weight(1f).fillMaxWidth()
                    .clickable(remember { MutableInteractionSource() }, indication = null, onClick = vm::onTap),
            ) {
                SiteBackground()
                when (level) {
                    PracticeLevel.SYLLABLES -> CraneScene(state)
                    PracticeLevel.SHORT_WORDS -> DumpTruckScene(state)
                    PracticeLevel.BIG_WORDS -> TrailerScene(state)
                }
                TurnCue(state, Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp))
            }
        }
        Celebration(state.celebrate)
        if (state.phase == PracticePhase.ROUND_DONE) {
            RoundComplete(state.starsEarned, state.newSticker, onPlayAgain = vm::playAgain, onHome = onBack)
        }
    }
}

/** After a checked answer: how close it was (stars) and, small, what was heard — for the grown-up. */
@Composable
private fun ClosenessBar(state: PracticeState) {
    val score = state.lastScore ?: return
    val s = LocalStrings.current
    val stars = when {
        score >= 0.8f -> 3
        score >= 0.55f -> 2
        score >= 0.3f -> 1
        else -> 0
    }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("⭐".repeat(stars) + "☆".repeat(3 - stars), fontSize = 26.sp)
        state.lastHeard?.let {
            Spacer(Modifier.width(10.dp))
            Text("${s.heardLabel}: \"$it\"", style = MaterialTheme.typography.labelMedium, color = KidColors.Ink.copy(alpha = 0.6f))
        }
    }
}

@Composable
private fun RoundDots(done: Int, total: Int) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        repeat(total.coerceAtMost(16)) { i ->
            Box(Modifier.size(14.dp).background(if (i < done) KidColors.Leaf else Color.White, CircleShape)
                .border(2.dp, KidColors.Leaf, CircleShape))
        }
    }
}

/** The picture of the target, with its syllables as beats (for the grown-up) that light up in the model. */
@Composable
private fun TargetCard(state: PracticeState, onTap: () -> Unit) {
    val target = state.target ?: return
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(state.beatPulse) {
        if (state.beatPulse > 0) { pulse.snapTo(1.18f); pulse.animateTo(1f, tween(450)) }
    }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        BouncyCard(Color.White, onTap, Modifier.size(110.dp).graphicsLayer { scaleX = pulse.value; scaleY = pulse.value }, CircleShape) {
            Text(target.emoji, fontSize = 60.sp)
        }
        Spacer(Modifier.width(14.dp))
        Rtl {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val step = state.step
                target.syllables.forEachIndexed { i, syllable ->
                    val active = state.activeBeat == i || state.activeBeat == -1
                    val current = step != null && !step.isBlend && step.text == syllable && target.syllables.size > 1
                    Surface(
                        color = when {
                            active -> KidColors.Sunshine
                            current -> KidColors.Peach.copy(alpha = 0.5f)
                            else -> Color.White
                        },
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = if (active) 6.dp else 1.dp,
                    ) {
                        HebrewText(syllable, style = MaterialTheme.typography.headlineSmall, color = KidColors.Ink,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp), forceNikud = true)
                    }
                }
            }
        }
    }
}

/** "Your turn" cue: ear while the phone talks; glowing mic (or hand) and a calm timer ring while listening. */
@Composable
private fun TurnCue(state: PracticeState, modifier: Modifier) {
    val glow by rememberInfiniteTransition().animateFloat(1f, 1.25f, infiniteRepeatable(tween(700), RepeatMode.Reverse))
    when (state.phase) {
        PracticePhase.MODELING -> Surface(color = Color.White, shape = CircleShape, shadowElevation = 4.dp,
            modifier = modifier.size(78.dp).graphicsLayer { scaleX = glow; scaleY = glow }) {
            Box(contentAlignment = Alignment.Center) { Text("👂", fontSize = 40.sp) }
        }
        PracticePhase.LISTENING -> {
            val voiceScale by animateFloatAsState(1f + state.voiceLevel * 1.5f, tween(80))
            val hand = state.tapOnly || state.cueLevel >= 2
            Box(modifier.size(130.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(90.dp).graphicsLayer { val sc = glow * voiceScale; scaleX = sc; scaleY = sc }
                    .background(KidColors.Coral.copy(alpha = 0.25f), CircleShape))
                CircularProgressIndicator(
                    progress = { 1f - state.listenProgress },
                    color = KidColors.Leaf, trackColor = Color.Transparent, strokeWidth = 6.dp,
                    modifier = Modifier.size(96.dp),
                )
                Surface(color = KidColors.Coral, shape = CircleShape, modifier = Modifier.size(76.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (hand) "👆" else "🎤", fontSize = 38.sp,
                            modifier = Modifier.graphicsLayer { if (hand) { scaleX = glow; scaleY = glow } })
                    }
                }
            }
        }
        else -> Unit
    }
}

/** Machine action animation 0→1→0, replayed each time [actionCount] changes. */
@Composable
private fun rememberAction(actionCount: Int, durationMs: Int = 1600): Float {
    val a = remember { Animatable(0f) }
    LaunchedEffect(actionCount) {
        if (actionCount > 0) {
            a.animateTo(1f, tween(durationMs / 2, easing = FastOutSlowInEasing))
            a.animateTo(0f, tween(durationMs / 2, easing = FastOutSlowInEasing))
        }
    }
    return a.value
}

/** Syllable Crane: every syllable said lifts the crate one floor; the last one lands it on top. */
@Composable
private fun CraneScene(state: PracticeState) {
    val target = state.total()
    val lift by animateFloatAsState(target, tween(1300, easing = FastOutSlowInEasing))
    val bob by rememberInfiniteTransition().animateFloat(-1f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse))
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = minOf(maxWidth, maxHeight * (100f / 70f))
        val left = (maxWidth - w) / 2
        val top = maxHeight - w * 0.7f
        Canvas(Modifier.fillMaxSize()) {
            val u = w.toPx() / 100f
            val o = Offset(left.toPx(), top.toPx())
            // building floors on the right, one per turn
            val floors = state.totalTurns.coerceAtLeast(1)
            for (i in 0 until floors) {
                val built = i < state.turnsDone
                drawRect(
                    if (built) Color(0xFF7FA7D9) else Color(0x33FFFFFF),
                    Offset(o.x + 70f * u, o.y + (64f - (i + 1) * (44f / floors)) * u),
                    Size(16f * u, 44f / floors * u - 1.5f * u),
                )
            }
            drawCrane(o, u, hookUp = lift + bob * 0.01f, crate = true)
        }
        val hook = craneHookCenter(Offset.Zero, 1f, lift)
        Text(
            state.target?.emoji ?: "", fontSize = 30.sp,
            modifier = Modifier.absoluteOffset(x = left + w * (hook.x / 100f) - 18.dp, y = top + w * (hook.y / 100f) - 4.dp),
        )
    }
}

private fun PracticeState.total(): Float = if (totalTurns == 0) 0f else turnsDone / totalTurns.toFloat()

/** Little Words Garage: the truck drives in, and each word tips a load onto the growing sand pile. */
@Composable
private fun DumpTruckScene(state: PracticeState) {
    val tilt = rememberAction(state.actionCount, 1800)
    val arrive = remember { Animatable(1f) }
    LaunchedEffect(state.targetIndex, state.targets) {
        arrive.snapTo(1f)
        arrive.animateTo(0f, tween(1300, easing = FastOutSlowInEasing))
    }
    val pile by animateFloatAsState(state.total(), tween(1500))
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = minOf(maxWidth * 0.75f, maxHeight * (100f / 70f) * 0.85f)
        val top = maxHeight - w * 0.7f - 8.dp
        Canvas(Modifier.fillMaxSize()) {
            val u = w.toPx() / 100f
            // sand pile grows on the right
            val pileW = size.width * (0.15f + 0.3f * pile)
            val pileH = size.height * (0.05f + 0.3f * pile)
            drawOval(MachineColors.Sand, Offset(size.width - pileW * 0.9f, size.height - pileH), Size(pileW * 1.4f, pileH * 2f))
            val x = (size.width - w.toPx()) * 0.35f + arrive.value * size.width
            drawDumpTruck(Offset(x, top.toPx()), u, tilt)
        }
    }
}

/** Big Words Builder: each syllable hooks one trailer onto the tractor; the whole word drives it away. */
@Composable
private fun TrailerScene(state: PracticeState) {
    val target = state.target ?: return
    val beats = target.syllables
    val doneBeats = when {
        state.steps.isEmpty() -> 0
        state.phase == PracticePhase.ACTING || state.phase == PracticePhase.ARRIVING -> state.stepIndex + if (state.phase == PracticePhase.ACTING) 1 else 0
        else -> state.stepIndex
    }.coerceAtMost(beats.size)
    val wordDone = state.phase == PracticePhase.ACTING && state.step?.isBlend == true
    val driveOff by animateFloatAsState(if (wordDone) -1.3f else 0f, tween(if (wordDone) 1600 else 0, easing = FastOutSlowInEasing))
    val arrive = remember { Animatable(1f) }
    LaunchedEffect(state.targetIndex, state.targets) {
        arrive.snapTo(1f)
        arrive.animateTo(0f, tween(1300, easing = FastOutSlowInEasing))
    }
    val puff = rememberAction(state.actionCount, 1200)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { BoxWithConstraints(Modifier.fillMaxSize()) {
        val unit = minOf(maxWidth / (beats.size + 1.6f), 120.dp)
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 26.dp)
                .graphicsLayer { translationX = (driveOff + arrive.value) * size.width; },
        ) {
            Canvas(Modifier.size(unit * 1.4f, unit)) {
                drawTractor(Offset.Zero, size.width / 100f, puff)
            }
            // trailers: first syllable is the rightmost (Hebrew reads right to left)
            Rtl {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
                    beats.forEachIndexed { i, syllable ->
                        val hooked = i < doneBeats || wordDone
                        val lit = state.activeBeat == i || state.activeBeat == -1
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                color = when {
                                    lit -> KidColors.Sunshine
                                    hooked -> KidColors.pick(i)
                                    else -> Color.White.copy(alpha = 0.5f)
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(unit * 0.95f, unit * 0.62f)
                                    .border(3.dp, if (hooked) MachineColors.Dark else Color.White, RoundedCornerShape(10.dp)),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    HebrewText(syllable, style = MaterialTheme.typography.titleLarge,
                                        color = if (hooked || lit) Color.White else KidColors.Ink, forceNikud = true)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(unit * 0.3f)) {
                                repeat(2) { Box(Modifier.size(unit * 0.2f).background(MachineColors.Dark, CircleShape)) }
                            }
                        }
                    }
                }
            }
        }
    } }
}

// ---------------------------------------------------------------- Free play

@Composable
fun FreePlayScreen(stars: Int, onBack: () -> Unit) {
    val s = LocalStrings.current
    val vm = koinViewModel<FreePlayViewModel>()
    val state by vm.state.collectAsStateWithLifecycle()
    val isHebrew = s === HebrewStrings
    KidScaffold(s.freePlay, stars, onBack, background = Color(0xFFEFF8FF), holdToExit = true) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(160.dp),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(Machine.entries) { machine ->
                val active = state.active == machine
                val action = rememberAction(if (active) state.tapCount else 0, 2000)
                BouncyCard(if (active) KidColors.Sunshine else Color.White, { vm.onMachine(machine) }, Modifier.aspectRatio(0.95f)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
                        MachineView(machine, action, Modifier.fillMaxWidth(), crateLabel = if (machine == Machine.CRANE) "" else null)
                        if (active) {
                            Rtl {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    machine.syllables.forEachIndexed { i, syl ->
                                        val lit = state.activeBeat == i || state.activeBeat == -1
                                        HebrewText(syl, style = MaterialTheme.typography.titleLarge,
                                            color = if (lit) KidColors.Coral else KidColors.Ink, forceNikud = true)
                                    }
                                }
                            }
                        } else {
                            Text(if (isHebrew) machine.nameHe else machine.nameEn, style = MaterialTheme.typography.titleMedium, color = KidColors.Ink)
                        }
                    }
                }
            }
        }
    }
}
