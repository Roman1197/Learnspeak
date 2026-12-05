package com.learnspeak.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.learnspeak.data.ProgressRepository
import com.learnspeak.data.SampleData
import com.learnspeak.domain.GameProgress
import com.learnspeak.domain.UiLanguage
import com.learnspeak.ui.HebrewStrings
import com.learnspeak.ui.LocalStrings
import com.learnspeak.ui.components.BouncyCard
import com.learnspeak.ui.components.HebrewText
import com.learnspeak.ui.components.KidButton
import com.learnspeak.ui.components.KidScaffold
import com.learnspeak.ui.components.Mascot
import com.learnspeak.ui.components.Rtl
import com.learnspeak.ui.components.wobble
import com.learnspeak.ui.theme.KidColors
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import kotlin.random.Random

/** Nikud Sound Lab: pick a consonant and a vowel mark and hear the blended syllable. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NikudLabScreen(stars: Int, onBack: () -> Unit) {
    val s = LocalStrings.current
    val vm = koinViewModel<NikudLabViewModel>()
    val state by vm.state.collectAsStateWithLifecycle()
    val isHebrewUi = s === HebrewStrings

    KidScaffold(s.nikudLab, stars, onBack, background = Color(0xFFF1ECFF)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            BouncyCard(KidColors.Grape, vm::say, Modifier.size(190.dp), CircleShape) {
                // Always show nikud here: it is the point of the lab.
                HebrewText(state.syllable, style = MaterialTheme.typography.displayLarge, color = Color.White, forceNikud = true)
            }
            Text(
                "${if (isHebrewUi) state.mark.nameHe else state.mark.nameEn} · \"${state.mark.sound}\"",
                style = MaterialTheme.typography.titleLarge,
                color = KidColors.Ink,
            )
            Rtl {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SampleData.nikud.forEachIndexed { i, mark ->
                        val selected = mark.id == state.mark.id
                        BouncyCard(
                            if (selected) KidColors.Coral else Color.White,
                            onClick = { vm.selectMark(mark) },
                            modifier = Modifier.size(72.dp),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            // Show the mark on a placeholder circle so it is visible on its own.
                            HebrewText("◌" + mark.mark, style = MaterialTheme.typography.headlineLarge,
                                color = if (selected) Color.White else KidColors.pick(i), forceNikud = true)
                        }
                    }
                }
            }
            Rtl {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    NikudLabViewModel.CONSONANTS.forEachIndexed { i, c ->
                        val selected = c == state.consonant
                        BouncyCard(
                            if (selected) KidColors.Ocean else KidColors.pick(i).copy(alpha = 0.85f),
                            onClick = { vm.selectConsonant(c) },
                            modifier = Modifier.size(60.dp),
                            shape = CircleShape,
                        ) {
                            HebrewText(c, style = MaterialTheme.typography.headlineMedium, color = Color.White, forceNikud = true)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ComingSoonScreen(title: String, emoji: String, stars: Int, onBack: () -> Unit) {
    val s = LocalStrings.current
    KidScaffold(title, stars, onBack) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(emoji, fontSize = 96.sp)
            Mascot(size = 96)
            Text(s.comingSoon, style = MaterialTheme.typography.headlineLarge, color = KidColors.Grape)
        }
    }
}

/** Sticker book: stickers unlock every few stars. */
@Composable
fun StickersScreen(stars: Int, onBack: () -> Unit) {
    val s = LocalStrings.current
    val progress by koinInject<ProgressRepository>().progress.collectAsStateWithLifecycle()
    KidScaffold(s.stickers, stars, onBack, background = Color(0xFFFFF4D6)) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(88.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    s.noStickersYet(GameProgress.STARS_PER_STICKER),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    color = KidColors.Ink,
                )
            }
            items(SampleData.stickers) { sticker ->
                val unlocked = sticker in progress.unlockedStickers
                Surface(
                    color = if (unlocked) Color.White else Color.White.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = if (unlocked) 4.dp else 0.dp,
                    modifier = Modifier.aspectRatio(1f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (unlocked) sticker else "❔", fontSize = 44.sp, modifier = Modifier.alpha(if (unlocked) 1f else 0.35f))
                    }
                }
            }
        }
    }
}

/** A simple addition question that young children can't easily answer. */
@Composable
fun ParentGateScreen(onBack: () -> Unit, onPassed: () -> Unit) {
    val s = LocalStrings.current
    val a = remember { Random.nextInt(6, 13) }
    val b = remember { Random.nextInt(5, 10) }
    val options = remember { listOf(a + b, a + b + Random.nextInt(1, 4), a + b - Random.nextInt(1, 4)).shuffled() }
    var wobbleFor by remember { mutableStateOf<Int?>(null) }
    var wobbleCount by remember { mutableIntStateOf(0) }

    KidScaffold(s.parentGateTitle, stars = 0, onBack = onBack) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("🔒", fontSize = 64.sp)
            Spacer(Modifier.height(16.dp))
            Text(s.parentGateQuestion(a, b), style = MaterialTheme.typography.headlineLarge, color = KidColors.Ink)
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                options.forEach { option ->
                    BouncyCard(
                        KidColors.Ocean,
                        onClick = {
                            if (option == a + b) onPassed() else {
                                wobbleFor = option; wobbleCount++
                            }
                        },
                        modifier = Modifier.size(84.dp).wobble(if (wobbleFor == option) wobbleCount else 0),
                        shape = CircleShape,
                    ) {
                        Text("$option", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    }
                }
            }
        }
    }
}

/** Parent dashboard: progress overview and settings. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentZoneScreen(onBack: () -> Unit, onWords: () -> Unit, onMoreGames: () -> Unit) {
    val s = LocalStrings.current
    val vm = koinViewModel<ParentViewModel>()
    val practiceVm = koinViewModel<PracticeParentViewModel>()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    var confirmReset by remember { mutableStateOf(false) }

    KidScaffold(s.dashboard, progress.stars, onBack, background = Color(0xFFF4F6FA)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("⭐", "${progress.stars}", s.stars, Modifier.weight(1f))
                StatCard("🔤", "${progress.practicedLetters.size}/${SampleData.letters.size}", s.lettersPracticed, Modifier.weight(1f))
                StatCard("📚", "${progress.practicedWords.size}/${SampleData.words.size}", s.wordsPracticed, Modifier.weight(1f))
            }

            PracticeSettingsSection(practiceVm)
            PracticeProgressSection(practiceVm)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KidButton("🎙️ ${s.wordsAndRecordings}", onWords, color = KidColors.Grape, modifier = Modifier.weight(1f))
            }
            KidButton("🎮 ${s.moreGames}", onMoreGames, color = KidColors.Ocean, modifier = Modifier.fillMaxWidth())

            Section(s.lettersPracticed) {
                Rtl {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SampleData.letters.forEach { l ->
                            val done = l.id in progress.practicedLetters
                            Surface(
                                color = if (done) KidColors.Leaf else Color(0xFFE3E6EE),
                                shape = CircleShape,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(l.char, style = MaterialTheme.typography.titleLarge, color = if (done) Color.White else KidColors.Ink)
                                }
                            }
                        }
                    }
                }
            }

            Section(s.showNikud) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HebrewText("שָׁלוֹם", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                    Switch(
                        checked = settings.showNikud,
                        onCheckedChange = vm::setShowNikud,
                        colors = SwitchDefaults.colors(checkedTrackColor = KidColors.Leaf),
                    )
                }
            }

            Section(s.language) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChoiceChip("עברית", settings.language == UiLanguage.HEBREW) { vm.setLanguage(UiLanguage.HEBREW) }
                    ChoiceChip("English", settings.language == UiLanguage.ENGLISH) { vm.setLanguage(UiLanguage.ENGLISH) }
                }
            }

            Section(s.sessionTimer) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 5, 10, 15, 20, 30).forEach { m ->
                        ChoiceChip(if (m == 0) s.noLimit else s.minutes(m), settings.sessionMinutes == m) { vm.setSessionMinutes(m) }
                    }
                }
            }

            Text(s.ttsHint, style = MaterialTheme.typography.bodyMedium, color = KidColors.Ink.copy(alpha = 0.7f))

            KidButton(
                if (confirmReset) s.resetConfirm else s.resetProgress,
                onClick = {
                    if (confirmReset) {
                        vm.resetProgress(); practiceVm.resetPracticeProgress(); confirmReset = false
                    } else confirmReset = true
                },
                color = KidColors.Coral,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun StatCard(emoji: String, value: String, label: String, modifier: Modifier = Modifier) {
    Surface(color = Color.White, shape = RoundedCornerShape(20.dp), shadowElevation = 2.dp, modifier = modifier) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 26.sp)
            Text(value, style = MaterialTheme.typography.titleLarge, color = KidColors.Ink)
            Text(label, style = MaterialTheme.typography.labelSmall, color = KidColors.Ink.copy(alpha = 0.7f), textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun Section(title: String, content: @Composable () -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(20.dp), shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = KidColors.Ink)
            content()
        }
    }
}

@Composable
internal fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    BouncyCard(if (selected) KidColors.Ocean else Color(0xFFE3E6EE), onClick, shape = RoundedCornerShape(50)) {
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) Color.White else KidColors.Ink,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

/** Earlier games, kept for later stages (reached from the Parent Zone so toddlers stay in the main game). */
@Composable
fun MoreGamesScreen(onBack: () -> Unit, onVehicleWorld: () -> Unit, onLetters: () -> Unit) {
    val s = LocalStrings.current
    KidScaffold(s.moreGames, stars = 0, onBack = onBack) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            KidButton("🚚 ${s.vehicleWorld}", onVehicleWorld, color = KidColors.Coral, modifier = Modifier.fillMaxWidth())
            KidButton("🔤 ${s.forOlderKids}", onLetters, color = KidColors.Grape, modifier = Modifier.fillMaxWidth())
        }
    }
}
