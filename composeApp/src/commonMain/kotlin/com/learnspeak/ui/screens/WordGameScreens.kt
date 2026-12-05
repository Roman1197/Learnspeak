package com.learnspeak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.learnspeak.domain.WordCategory
import com.learnspeak.ui.HebrewStrings
import com.learnspeak.ui.LocalStrings
import com.learnspeak.ui.components.BouncyCard
import com.learnspeak.ui.components.Celebration
import com.learnspeak.ui.components.HebrewText
import com.learnspeak.ui.components.KidScaffold
import com.learnspeak.ui.components.Rtl
import com.learnspeak.ui.components.RoundComplete
import com.learnspeak.ui.components.wobble
import com.learnspeak.ui.theme.KidColors
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

@Composable
private fun RoundProgress(index: Int, size: Int) {
    LinearProgressIndicator(
        progress = { if (size == 0) 0f else index / size.toFloat() },
        color = KidColors.Leaf,
        trackColor = Color.White,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(12.dp),
    )
}

/** Word Builder: drag (or tap) letter tiles into the slots, right to left. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordBuilderScreen(stars: Int, onBack: () -> Unit) {
    val s = LocalStrings.current
    val vm = koinViewModel<WordBuilderViewModel>()
    val state by vm.state.collectAsStateWithLifecycle()
    var slotsBounds by remember { mutableStateOf(Rect.Zero) }

    KidScaffold(s.wordBuilder, stars, onBack) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            RoundProgress(state.wordIndex + if (state.wordSolved) 1 else 0, state.roundSize)
            Text(s.buildTheWord, style = MaterialTheme.typography.titleLarge, color = KidColors.Ink)

            // Picture + audio hint.
            BouncyCard(KidColors.Cloud, vm::sayWord, Modifier.size(170.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.word.emoji, fontSize = 84.sp)
                    Text("🔊", fontSize = 26.sp)
                }
            }
            if (state.wordSolved) {
                Rtl { HebrewText(state.word.nikud, style = MaterialTheme.typography.displaySmall, color = KidColors.Coral) }
            }

            // Slots: first letter on the right.
            Rtl {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .onGloballyPositioned { slotsBounds = it.boundsInRoot() }
                        .padding(8.dp),
                ) {
                    state.slots.forEach { letter ->
                        Surface(
                            color = if (letter != null) KidColors.Leaf else Color.White,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.size(70.dp).border(3.dp, KidColors.Leaf, RoundedCornerShape(18.dp)),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(letter ?: "", style = MaterialTheme.typography.displaySmall, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Letter tiles.
            Rtl {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                ) {
                    state.tiles.forEach { tile ->
                        DraggableTile(
                            char = tile.char,
                            used = tile.used,
                            wobble = tile.wobble,
                            colorIndex = tile.id,
                            dropTarget = slotsBounds,
                            onPlace = { vm.onTile(tile.id) },
                        )
                    }
                }
            }
        }
        Celebration(state.celebrate)
        if (state.roundComplete) {
            RoundComplete(state.starsEarned, state.newSticker, onPlayAgain = vm::playAgain, onHome = onBack)
        }
    }
}

@Composable
private fun DraggableTile(
    char: String,
    used: Boolean,
    wobble: Int,
    colorIndex: Int,
    dropTarget: Rect,
    onPlace: () -> Unit,
) {
    var origin by remember { mutableStateOf(Rect.Zero) }
    var drag by remember { mutableStateOf(Offset.Zero) }
    val currentTarget by rememberUpdatedState(dropTarget)
    val currentOnPlace by rememberUpdatedState(onPlace)
    Box(
        Modifier
            .size(64.dp)
            .onGloballyPositioned { origin = it.boundsInRoot() }
            .zIndex(if (drag != Offset.Zero) 1f else 0f)
            .offset { IntOffset(drag.x.roundToInt(), drag.y.roundToInt()) }
            .wobble(wobble)
            .alpha(if (used) 0.15f else 1f)
            .pointerInput(used) {
                if (used) return@pointerInput
                detectDragGestures(
                    onDragEnd = {
                        val dropPoint = origin.center + drag
                        drag = Offset.Zero
                        if (currentTarget.inflate(24f).contains(dropPoint)) currentOnPlace()
                    },
                    onDragCancel = { drag = Offset.Zero },
                    onDrag = { change, amount ->
                        change.consume()
                        drag += amount
                    },
                )
            },
    ) {
        BouncyCard(
            KidColors.pick(colorIndex),
            onClick = { if (!used) onPlace() },
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(char, style = MaterialTheme.typography.headlineLarge, color = Color.White)
        }
    }
}

/** Picture Match: hear and read a word, tap the matching picture. */
@Composable
fun PictureMatchScreen(stars: Int, onBack: () -> Unit) {
    val s = LocalStrings.current
    val vm = koinViewModel<PictureMatchViewModel>()
    val state by vm.state.collectAsStateWithLifecycle()
    val isHebrewUi = s === HebrewStrings

    KidScaffold(s.pictureMatch, stars, onBack) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Category chips.
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CategoryChip("✨ ${s.allWords}", state.category == null) { vm.selectCategory(null) }
                WordCategory.entries.forEach { c ->
                    val label = if (isHebrewUi) c.nameHe else c.nameEn
                    CategoryChip("${c.emoji} $label", state.category == c) { vm.selectCategory(c) }
                }
            }
            RoundProgress(state.questionIndex + if (state.solved) 1 else 0, state.roundSize)
            Text(s.whichPicture, style = MaterialTheme.typography.titleLarge, color = KidColors.Ink)
            BouncyCard(KidColors.Cloud, vm::sayWord, Modifier.padding(horizontal = 24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 28.dp, vertical = 10.dp)) {
                    Text("🔊 ", fontSize = 30.sp)
                    Rtl { HebrewText(state.target.nikud, style = MaterialTheme.typography.displaySmall, color = KidColors.Ocean) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(horizontal = 12.dp)) {
                state.options.forEach { option ->
                    val isAnswer = state.solved && option.id == state.target.id
                    BouncyCard(
                        if (isAnswer) KidColors.Leaf else KidColors.Cloud,
                        onClick = { vm.onOption(option.id) },
                        modifier = Modifier.size(104.dp).wobble(state.wobble[option.id] ?: 0),
                    ) {
                        Text(option.emoji, fontSize = 60.sp)
                    }
                }
            }
        }
        Celebration(state.celebrate)
        if (state.roundComplete) {
            RoundComplete(state.starsEarned, state.newSticker, onPlayAgain = vm::playAgain, onHome = onBack)
        }
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    BouncyCard(
        if (selected) KidColors.Grape else Color.White,
        onClick,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) Color.White else KidColors.Ink,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}
