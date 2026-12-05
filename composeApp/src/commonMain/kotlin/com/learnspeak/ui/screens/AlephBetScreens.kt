package com.learnspeak.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.learnspeak.data.SampleData
import com.learnspeak.ui.LocalStrings
import com.learnspeak.ui.components.BouncyCard
import com.learnspeak.ui.components.Celebration
import com.learnspeak.ui.components.HebrewText
import com.learnspeak.ui.components.KidButton
import com.learnspeak.ui.components.KidScaffold
import com.learnspeak.ui.components.Rtl
import com.learnspeak.ui.components.RoundComplete
import com.learnspeak.ui.components.wobble
import com.learnspeak.ui.theme.KidColors
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.learnspeak.data.ProgressRepository

private val SeaGradient = Brush.verticalGradient(listOf(Color(0xFF9EE3FF), Color(0xFF5BC0EB)))

/** Aleph-Bet Islands: all 22 letters plus the 5 final forms. */
@Composable
fun AlephBetScreen(stars: Int, onBack: () -> Unit, onLetter: (String) -> Unit) {
    val s = LocalStrings.current
    val progress by koinInject<ProgressRepository>().progress.collectAsStateWithLifecycle()
    KidScaffold(s.alephBet, stars, onBack, background = Color(0xFF9EE3FF)) {
        Box(Modifier.fillMaxSize().background(SeaGradient)) {
            Rtl {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 84.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(SampleData.letters, key = { it.id }) { letter ->
                        val index = SampleData.letters.indexOf(letter)
                        BouncyCard(
                            KidColors.pick(index),
                            onClick = { onLetter(letter.id) },
                            modifier = Modifier.aspectRatio(1f),
                            shape = CircleShape,
                        ) {
                            Text(letter.char, style = MaterialTheme.typography.displaySmall, color = Color.White)
                            if (letter.id in progress.practicedLetters) {
                                Text("⭐", fontSize = 16.sp, modifier = Modifier.align(Alignment.TopEnd).padding(6.dp))
                            }
                            if (letter.isFinal) {
                                Text("סוֹפִית", style = MaterialTheme.typography.labelSmall, color = Color.White,
                                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/** One letter: its name, its sound, an illustrated word card and the bubble game. */
@Composable
fun LetterScreen(letterId: String, stars: Int, onBack: () -> Unit, onPlay: () -> Unit) {
    val s = LocalStrings.current
    val vm = koinViewModel<LetterViewModel>(key = "letter-$letterId") { parametersOf(letterId) }
    val letter = vm.letter
    val word = vm.example
    val bounce = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val color = KidColors.pick(SampleData.letters.indexOf(letter))

    KidScaffold(letter.nameEn, stars, onBack) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BouncyCard(color, onClick = {
                vm.speakName()
                scope.launch { bounce.snapTo(1.25f); bounce.animateTo(1f, tween(400)) }
            }, modifier = Modifier.size(180.dp).graphicsLayer { scaleX = bounce.value; scaleY = bounce.value }, shape = CircleShape) {
                Text(letter.char, style = MaterialTheme.typography.displayLarge, color = Color.White)
            }
            HebrewText(letter.nameHe, style = MaterialTheme.typography.headlineLarge, color = KidColors.Ink, forceNikud = true)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KidButton("🔊 ${s.letterName}", vm::speakName, color = KidColors.Ocean)
                KidButton("🎵 ${s.letterSound}", vm::speakSound, color = KidColors.Grape)
            }
            BouncyCard(KidColors.Cloud, vm::speakWord, Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                    Text(word.emoji, fontSize = 88.sp)
                    Rtl {
                        HebrewText(word.nikud, style = MaterialTheme.typography.displaySmall, color = color)
                    }
                    Text(word.english, style = MaterialTheme.typography.titleMedium, color = KidColors.Ink.copy(alpha = 0.6f))
                }
            }
            KidButton("🎈 ${s.playBubbles}", onPlay, color = KidColors.Coral)
        }
    }
}

/** Pop every bubble that holds the target letter. */
@Composable
fun BubblePopScreen(letterId: String, stars: Int, onBack: () -> Unit, onHome: () -> Unit) {
    val s = LocalStrings.current
    val vm = koinViewModel<BubblePopViewModel>(key = "bubble-$letterId") { parametersOf(letterId) }
    val state by vm.state.collectAsStateWithLifecycle()
    val transition = rememberInfiniteTransition()

    KidScaffold(s.findTheLetter, stars, onBack, background = Color(0xFFDDF3FF)) {
        Column(Modifier.fillMaxSize()) {
            BouncyCard(KidColors.Cloud, vm::repeatPrompt, Modifier.align(Alignment.CenterHorizontally).padding(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                    Text("🔊 ", fontSize = 28.sp)
                    Text(state.target.char, style = MaterialTheme.typography.displaySmall, color = KidColors.Coral)
                }
            }
            BoxWithConstraints(Modifier.fillMaxSize().padding(8.dp)) {
                val bubbleSize = 96.dp
                state.bubbles.forEach { bubble -> key(bubble.id) {
                    val drift by transition.animateFloat(
                        initialValue = -10f,
                        targetValue = 10f,
                        animationSpec = infiniteRepeatable(
                            tween(1400 + bubble.id * 170, easing = FastOutSlowInEasing),
                            RepeatMode.Reverse,
                        ),
                    )
                    val popScale by animateFloatAsState(if (bubble.popped) 1.7f else 1f, tween(250))
                    val popAlpha by animateFloatAsState(if (bubble.popped) 0f else 1f, tween(250))
                    val x = maxWidth * bubble.x - bubbleSize / 2
                    val y = maxHeight * bubble.y - bubbleSize / 2
                    Box(
                        Modifier
                            .offset(x, y)
                            .size(bubbleSize)
                            .graphicsLayer {
                                translationY = drift * 2
                                scaleX = popScale
                                scaleY = popScale
                            }
                            .alpha(popAlpha)
                            .wobble(bubble.wobble),
                    ) {
                        BouncyCard(
                            KidColors.pick(bubble.colorIndex).copy(alpha = 0.85f),
                            onClick = { vm.onBubbleTapped(bubble.id) },
                            modifier = Modifier.fillMaxSize().border(3.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                            shape = CircleShape,
                        ) {
                            Text(bubble.char, style = MaterialTheme.typography.headlineLarge, color = Color.White)
                        }
                    }
                } }
            }
        }
        val popped = state.bubbles.count { it.popped }
        Celebration(trigger = popped)
        if (state.complete) {
            RoundComplete(state.starsEarned, state.newSticker, onPlayAgain = vm::newRound, onHome = onHome)
        }
    }
}
