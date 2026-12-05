package com.learnspeak.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.learnspeak.data.SpeechItem
import com.learnspeak.data.SpeechPack
import com.learnspeak.ui.HebrewStrings
import com.learnspeak.ui.LocalStrings
import com.learnspeak.ui.components.BouncyCard
import com.learnspeak.ui.components.Celebration
import com.learnspeak.ui.components.HebrewText
import com.learnspeak.ui.components.HoldToOpenButton
import com.learnspeak.ui.components.KidButton
import com.learnspeak.ui.components.KidScaffold
import com.learnspeak.ui.components.Mascot
import com.learnspeak.ui.components.Rtl
import com.learnspeak.ui.components.RoundComplete
import com.learnspeak.ui.components.StarBadge
import com.learnspeak.ui.components.wobble
import com.learnspeak.ui.theme.KidColors
import org.koin.compose.viewmodel.koinViewModel

private val SkyGradient = Brush.verticalGradient(listOf(Color(0xFF8FD3FF), Color(0xFFDFF4FF)))
private val Grass = Color(0xFF7BC74D)
private val Road = Color(0xFF5B5F6B)

/** Sky, hills, grass and a road along the bottom. */
@Composable
private fun CountryScene(modifier: Modifier = Modifier, roadFraction: Float = 0.22f) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(SkyGradient)
        drawCircle(Color(0xFFFFD84D), radius = size.minDimension * 0.08f, center = Offset(size.width * 0.82f, size.height * 0.12f))
        val horizon = size.height * 0.55f
        drawOval(Color(0xFF9BD770), Offset(-size.width * 0.2f, horizon - size.height * 0.12f), Size(size.width * 0.9f, size.height * 0.35f))
        drawOval(Color(0xFF8ACB5F), Offset(size.width * 0.35f, horizon - size.height * 0.09f), Size(size.width * 0.9f, size.height * 0.3f))
        drawRect(Grass, Offset(0f, horizon), Size(size.width, size.height - horizon))
        val roadTop = size.height * (1f - roadFraction)
        drawRect(Road, Offset(0f, roadTop), Size(size.width, size.height * roadFraction))
        val mid = roadTop + size.height * roadFraction / 2
        drawLine(
            Color.White, Offset(0f, mid), Offset(size.width, mid), strokeWidth = 8f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(40f, 30f)),
        )
    }
}

// ---------------------------------------------------------------- Home

@Composable
fun VehicleHomeScreen(
    stars: Int,
    onSoundGarage: () -> Unit,
    onSayAndDrive: () -> Unit,
    onWhereIsIt: () -> Unit,
    onLetters: () -> Unit,
    onStickers: () -> Unit,
    onParentZone: () -> Unit,
) {
    val s = LocalStrings.current
    val transition = rememberInfiniteTransition()
    val drive by transition.animateFloat(
        initialValue = 1.1f, targetValue = -0.2f,
        animationSpec = infiniteRepeatable(tween(7000, easing = androidx.compose.animation.core.LinearEasing)),
    )
    Box(Modifier.fillMaxSize()) {
        CountryScene(roadFraction = 0.12f)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // A tractor keeps driving along the road in the background.
            Text(
                "🚜", fontSize = 56.sp,
                modifier = Modifier.absoluteOffset(x = maxWidth * drive, y = maxHeight * 0.88f - 40.dp),
            )
        }
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Mascot(size = 64)
                Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(s.vehicleWorld, style = MaterialTheme.typography.headlineMedium, color = KidColors.Ink)
                    Text(s.vehicleWorldSub, style = MaterialTheme.typography.titleMedium, color = KidColors.Ink)
                }
                StarBadge(stars)
            }
            BigGameTile("🚜🔊", s.soundGarage, KidColors.Peach, onSoundGarage, Modifier.weight(1f))
            BigGameTile("🎤🚚", s.sayAndDrive, KidColors.Coral, onSayAndDrive, Modifier.weight(1f))
            BigGameTile("👂🚒", s.whereIsIt, KidColors.Ocean, onWhereIsIt, Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SmallTile("🌟", s.stickers, KidColors.Sunshine, onStickers, Modifier.weight(1f))
                SmallTile("🔤", s.forOlderKids, KidColors.Grape, onLetters, Modifier.weight(1f))
            }
            Box(Modifier.fillMaxWidth().padding(bottom = 64.dp), contentAlignment = Alignment.Center) {
                HoldToOpenButton(label = "${s.parentZone} · ${s.holdToOpen}", onOpen = onParentZone)
            }
        }
    }
}

@Composable
private fun BigGameTile(emoji: String, title: String, color: Color, onClick: () -> Unit, modifier: Modifier) {
    BouncyCard(color, onClick, modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(emoji, fontSize = 54.sp)
            Spacer(Modifier.size(16.dp))
            Text(title, style = MaterialTheme.typography.headlineSmall, color = Color.White, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun SmallTile(emoji: String, title: String, color: Color, onClick: () -> Unit, modifier: Modifier) {
    BouncyCard(color, onClick, modifier.height(64.dp), RoundedCornerShape(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp)) {
            Text(emoji, fontSize = 26.sp)
            Spacer(Modifier.size(6.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
        }
    }
}

@Composable
private fun PackTabs(selected: SpeechPack?, packs: List<SpeechPack>, onSelect: (SpeechPack) -> Unit, big: Boolean = false) {
    val isHebrew = LocalStrings.current === HebrewStrings
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(horizontal = 12.dp)) {
        packs.forEach { p ->
            val on = p == selected
            BouncyCard(
                if (on) KidColors.Grape else Color.White,
                { onSelect(p) },
                if (big) Modifier.weight(1f).aspectRatio(0.8f) else Modifier,
                RoundedCornerShape(if (big) 28.dp else 50.dp),
            ) {
                if (big) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(p.vehicle, fontSize = 52.sp)
                        Text(p.emoji, fontSize = 36.sp)
                        Text(if (isHebrew) p.nameHe else p.nameEn, style = MaterialTheme.typography.titleMedium,
                            color = if (on) Color.White else KidColors.Ink, textAlign = TextAlign.Center)
                    }
                } else {
                    Text(
                        "${p.emoji} ${if (isHebrew) p.nameHe else p.nameEn}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (on) Color.White else KidColors.Ink,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Sound Garage

@Composable
fun SoundGarageScreen(stars: Int, onBack: () -> Unit) {
    val s = LocalStrings.current
    val vm = koinViewModel<SoundGarageViewModel>()
    val state by vm.state.collectAsStateWithLifecycle()
    KidScaffold(s.soundGarage, stars, onBack, background = Color(0xFFFFF1DE)) {
        Column(Modifier.fillMaxSize()) {
            PackTabs(state.pack, listOf(SpeechPack.VEHICLES, SpeechPack.FARM), vm::selectPack)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(140.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(vm.items, key = { it.id }) { item ->
                    GarageCard(item, active = state.activeId == item.id, tapCount = state.tapCount) { vm.onTap(item) }
                }
            }
        }
    }
}

@Composable
private fun GarageCard(item: SpeechItem, active: Boolean, tapCount: Int, onTap: () -> Unit) {
    // On tap the vehicle drives off and comes back; animals jump.
    val move = remember { Animatable(0f) }
    LaunchedEffect(active, tapCount) {
        if (active) {
            move.snapTo(0f)
            move.animateTo(1f, tween(1400, easing = FastOutSlowInEasing))
            move.snapTo(0f)
        }
    }
    val isVehicle = item.pack == SpeechPack.VEHICLES
    BouncyCard(if (active) KidColors.Sunshine else Color.White, onTap, Modifier.aspectRatio(1f)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                item.emoji, fontSize = 72.sp,
                modifier = Modifier.graphicsLayer {
                    val p = move.value
                    if (isVehicle) {
                        // drive left off the card, reappear from the right
                        translationX = if (p < 0.5f) -p * 2 * 260f else (1f - p) * 2 * 260f
                    } else {
                        translationY = -kotlin.math.sin(p * kotlin.math.PI * 3).toFloat().let { kotlin.math.abs(it) } * 60f
                    }
                },
            )
            if (active && item.sound != null) {
                Rtl { HebrewText(item.sound, style = MaterialTheme.typography.titleLarge, color = KidColors.Coral, forceNikud = true) }
            }
        }
    }
}

// ---------------------------------------------------------------- Say & Drive

@Composable
fun SayAndDriveScreen(stars: Int, onBack: () -> Unit) {
    val s = LocalStrings.current
    val vm = koinViewModel<SayAndDriveViewModel>()
    val state by vm.state.collectAsStateWithLifecycle()

    KidScaffold(s.sayAndDrive, stars, onBack = if (state.phase == DrivePhase.CHOOSE_PACK) onBack else vm::backToPacks) {
        if (state.phase == DrivePhase.CHOOSE_PACK) {
            Column(
                Modifier.fillMaxSize().padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Mascot(size = 90)
                PackTabs(null, SpeechPack.entries, vm::choosePack, big = true)
                if (!state.micAvailable) {
                    Text(s.micOff, style = MaterialTheme.typography.bodyMedium, color = KidColors.Ink,
                        textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 24.dp))
                }
            }
            return@KidScaffold
        }

        Box(Modifier.fillMaxSize()) {
            CountryScene()
            DriveRoad(state)
            Column(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val item = state.current
                if (item != null) {
                    val bounce by rememberInfiniteTransition().animateFloat(
                        0.95f, 1.08f, infiniteRepeatable(tween(600), RepeatMode.Reverse),
                    )
                    BouncyCard(Color.White, vm::prompt, Modifier.size(170.dp), CircleShape) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(item.emoji, fontSize = 82.sp,
                                modifier = Modifier.graphicsLayer {
                                    val sc = if (state.phase == DrivePhase.LISTENING) bounce else 1f
                                    scaleX = sc; scaleY = sc
                                })
                            Text("🔊", fontSize = 22.sp)
                        }
                    }
                    Surface(color = Color.White.copy(alpha = 0.9f), shape = RoundedCornerShape(50)) {
                        Rtl {
                            HebrewText(item.target, style = MaterialTheme.typography.headlineMedium, color = KidColors.Coral,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp), forceNikud = true)
                        }
                    }
                    MicIndicator(state)
                }
            }
            // Grown-up helper: counts an attempt when the mic is off or doesn't pick it up.
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.BottomCenter) {
                if (state.phase == DrivePhase.LISTENING || state.phase == DrivePhase.PROMPTING) {
                    KidButton(s.saidIt, vm::onSaid, color = KidColors.Leaf, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
            Celebration(state.celebrate)
            if (state.phase == DrivePhase.DONE) {
                RoundComplete(state.starsEarned, state.newSticker, onPlayAgain = vm::playAgain, onHome = onBack)
            }
        }
    }
}

@Composable
private fun MicIndicator(state: SayAndDriveUiState) {
    val s = LocalStrings.current
    val listening = state.phase == DrivePhase.LISTENING
    val ring by animateFloatAsState(if (listening) 1f + state.voiceLevel * 1.6f else 1f, tween(80))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
            Box(
                Modifier.size(52.dp).graphicsLayer { scaleX = ring; scaleY = ring }
                    .background(if (listening) KidColors.Coral.copy(alpha = 0.35f) else Color.Transparent, CircleShape),
            )
            Surface(color = if (listening) KidColors.Coral else Color.LightGray, shape = CircleShape, modifier = Modifier.size(52.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(if (state.micAvailable) "🎤" else "🙊", fontSize = 26.sp) }
            }
        }
        if (listening) {
            Column {
                Text(s.yourTurn, style = MaterialTheme.typography.titleLarge, color = KidColors.Ink)
                LinearProgressIndicator(
                    progress = { state.voiceProgress },
                    color = KidColors.Leaf, trackColor = Color.White,
                    modifier = Modifier.size(width = 120.dp, height = 10.dp),
                )
            }
        }
    }
}

/** The road with one stop per item; the vehicle drives right-to-left from stop to stop. */
@Composable
private fun DriveRoad(state: SayAndDriveUiState) {
    val stops = state.items.size
    if (stops == 0) return
    val position by animateFloatAsState(state.position.toFloat(), tween(1600, easing = FastOutSlowInEasing))
    val wiggle by rememberInfiniteTransition().animateFloat(-3f, 3f, infiniteRepeatable(tween(120), RepeatMode.Reverse))
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val roadY = maxHeight * 0.89f
        // x for a point along the route: start on the right edge, finish on the left.
        fun xAt(p: Float) = maxWidth * (0.88f - 0.76f * (p / stops))
        // Stops (items) and the destination.
        state.items.forEachIndexed { i, item ->
            Text(
                if (i < state.position) "✅" else item.emoji, fontSize = 30.sp,
                modifier = Modifier.absoluteOffset(x = xAt(i.toFloat()) - 18.dp, y = roadY - 120.dp),
            )
        }
        Text(state.pack.destination, fontSize = 44.sp,
            modifier = Modifier.absoluteOffset(x = xAt(stops.toFloat()) - 26.dp, y = roadY - 120.dp))
        val moving = kotlin.math.abs(position - state.position) > 0.01f
        Text(
            state.pack.vehicle, fontSize = 64.sp,
            modifier = Modifier
                .absoluteOffset(x = xAt(position) - 40.dp, y = roadY - 78.dp)
                .graphicsLayer { translationY = if (moving) wiggle else 0f },
        )
    }
}

// ---------------------------------------------------------------- Where is it?

@Composable
fun WhereIsItScreen(stars: Int, onBack: () -> Unit) {
    val s = LocalStrings.current
    val vm = koinViewModel<WhereIsItViewModel>()
    val state by vm.state.collectAsStateWithLifecycle()
    KidScaffold(s.whereIsIt, stars, onBack, background = Color(0xFFE6F4FF)) {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            LinearProgressIndicator(
                progress = { (state.questionIndex + if (state.solved) 1 else 0) / state.roundSize.toFloat() },
                color = KidColors.Leaf, trackColor = Color.White,
                modifier = Modifier.fillMaxWidth().height(12.dp),
            )
            BouncyCard(KidColors.Ocean, vm::ask, Modifier.size(110.dp), CircleShape) {
                Text("👂🔊", fontSize = 36.sp)
            }
            val columns = if (state.options.size <= 2) 1 else 2
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxHeight(),
            ) {
                items(state.options, key = { it.id }) { option ->
                    val right = state.solved && option.id == state.target.id
                    BouncyCard(
                        if (right) KidColors.Leaf else Color.White,
                        { vm.onOption(option) },
                        Modifier.fillMaxWidth().height(if (columns == 1) 200.dp else 160.dp).wobble(state.wobble[option.id] ?: 0),
                    ) {
                        Text(option.emoji, fontSize = if (columns == 1) 110.sp else 84.sp)
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(8.dp)) }
            }
        }
        Celebration(state.celebrate)
        if (state.roundComplete) {
            RoundComplete(state.starsEarned, state.newSticker, onPlayAgain = vm::playAgain, onHome = onBack)
        }
    }
}
