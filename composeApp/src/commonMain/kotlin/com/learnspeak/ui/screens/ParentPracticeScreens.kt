package com.learnspeak.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.learnspeak.practice.AnswerCheck
import com.learnspeak.practice.InputMode
import com.learnspeak.practice.Strictness
import com.learnspeak.practice.MicSensitivity
import com.learnspeak.practice.PracticeLevel
import com.learnspeak.practice.PracticeTarget
import com.learnspeak.ui.HebrewStrings
import com.learnspeak.ui.LocalStrings
import com.learnspeak.ui.components.BouncyCard
import com.learnspeak.ui.components.HebrewText
import com.learnspeak.ui.components.KidButton
import com.learnspeak.ui.components.KidScaffold
import com.learnspeak.ui.components.Rtl
import com.learnspeak.ui.theme.KidColors
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PracticeSettingsSection(vm: PracticeParentViewModel) {
    val s = LocalStrings.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    Section(s.practiceSettings) {
        Label(s.listenWindow)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 8, 10, 15, 20).forEach { n ->
                ChoiceChip(s.seconds(n), settings.listenSeconds == n) { vm.updateSettings { it.copy(listenSeconds = n) } }
            }
        }
        Label(s.speechSpeed)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0.55f to "🐢🐢", 0.65f to "🐢 ${s.slow}", 0.75f to "🙂", 0.9f to s.normal).forEach { (rate, label) ->
                ChoiceChip(label, settings.speechRate == rate) { vm.updateSettings { it.copy(speechRate = rate) } }
            }
        }
        Label(s.syllablePause)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(500, 800, 1200, 1600).forEach { ms ->
                ChoiceChip("${ms / 1000.0}s", settings.syllablePauseMs == ms) { vm.updateSettings { it.copy(syllablePauseMs = ms) } }
            }
        }
        Label(s.inputModeLabel)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip("🎤 ${s.voiceAndTap}", settings.inputMode == InputMode.VOICE_AND_TAP) {
                vm.updateSettings { it.copy(inputMode = InputMode.VOICE_AND_TAP) }
            }
            ChoiceChip("👆 ${s.tapOnly}", settings.inputMode == InputMode.TAP_ONLY) {
                vm.updateSettings { it.copy(inputMode = InputMode.TAP_ONLY) }
            }
        }
        if (settings.inputMode == InputMode.VOICE_AND_TAP) {
            Label(s.answerCheck)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip("🎯 ${s.closeMatch}", settings.answerCheck == AnswerCheck.CLOSE_MATCH) {
                    vm.updateSettings { it.copy(answerCheck = AnswerCheck.CLOSE_MATCH) }
                }
                ChoiceChip("🔊 ${s.anySound}", settings.answerCheck == AnswerCheck.ANY_SOUND) {
                    vm.updateSettings { it.copy(answerCheck = AnswerCheck.ANY_SOUND) }
                }
            }
            if (settings.answerCheck == AnswerCheck.CLOSE_MATCH) {
                var available by remember { mutableStateOf(vm.speechCheckAvailable()) }
                Text(if (available) s.speechReady else s.speechMissing, style = MaterialTheme.typography.bodyMedium, color = KidColors.Ink)
                if (!available) {
                    KidButton("⬇️ ${s.downloadPack}", { vm.downloadSpeechPack(); available = vm.speechCheckAvailable() }, color = KidColors.Ocean)
                }
                Label(s.strictnessLabel)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Strictness.LENIENT to s.lenient, Strictness.MEDIUM to s.medium, Strictness.STRICT to s.strict).forEach { (v, label) ->
                        ChoiceChip(label, settings.strictness == v) { vm.updateSettings { it.copy(strictness = v) } }
                    }
                }
                Label(s.triesLabel)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2, 3, 5).forEach { n ->
                        ChoiceChip("$n", settings.maxTries == n) { vm.updateSettings { it.copy(maxTries = n) } }
                    }
                }
            }
            Label(s.micSensitivity)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(MicSensitivity.LOW to s.low, MicSensitivity.MEDIUM to s.medium, MicSensitivity.HIGH to s.high).forEach { (m, label) ->
                    ChoiceChip(label, settings.micSensitivity == m) { vm.updateSettings { it.copy(micSensitivity = m) } }
                }
            }
        }
        Label(s.roundSize)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(3, 5, 8).forEach { n ->
                ChoiceChip("$n", settings.roundSize == n) { vm.updateSettings { it.copy(roundSize = n) } }
            }
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = KidColors.Ink.copy(alpha = 0.75f))
}

@Composable
internal fun PracticeProgressSection(vm: PracticeParentViewModel) {
    val s = LocalStrings.current
    val progress by vm.progress.collectAsStateWithLifecycle()
    Section(s.practiceProgress) {
        Text("🏁 ${s.sessions}: ${progress.sessionsCompleted}", style = MaterialTheme.typography.titleMedium, color = KidColors.Ink)
        val practised = vm.allTargets()
            .mapNotNull { t -> progress.perTarget[t.id]?.let { t to it } }
            .sortedByDescending { it.second.turns }
        if (practised.isEmpty()) {
            Text(s.noProgressYet, style = MaterialTheme.typography.bodyMedium)
        }
        practised.take(30).forEach { (target, stats) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(target.emoji, fontSize = 22.sp)
                Spacer(Modifier.width(6.dp))
                Rtl { HebrewText(target.word, style = MaterialTheme.typography.titleMedium, forceNikud = true) }
                Spacer(Modifier.weight(1f))
                Text(
                    "🎯${stats.close}  🎤${stats.voice}  👆${stats.tap}  🤝${stats.together + stats.tried}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KidColors.Ink,
                )
            }
            stats.lastHeard?.let { heard ->
                Text("   ${s.heardLabel}: \"$heard\" · ${(stats.bestScore * 100).toInt()}%", style = MaterialTheme.typography.labelSmall,
                    color = KidColors.Ink.copy(alpha = 0.7f))
            }
        }
        Text("🎯 ${s.closeMatch} · 🎤 ${s.byVoice} · 👆 ${s.byTap} · 🤝 ${s.together}", style = MaterialTheme.typography.labelSmall)
    }
}

/** Choose targets, add custom words, and record the therapist's/parent's own voice. */
@Composable
fun WordsAndRecordingsScreen(onBack: () -> Unit) {
    val s = LocalStrings.current
    val vm = koinViewModel<PracticeParentViewModel>()
    val disabled by vm.disabled.collectAsStateWithLifecycle()
    val custom by vm.custom.collectAsStateWithLifecycle()
    val recording by vm.recordingText.collectAsStateWithLifecycle()
    val version by vm.recordingsVersion.collectAsStateWithLifecycle()
    var level by remember { mutableStateOf(PracticeLevel.SYLLABLES) }
    val isHebrew = s === HebrewStrings

    KidScaffold(s.wordsAndRecordings, stars = 0, onBack = onBack, background = Color(0xFFF4F6FA)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PracticeLevel.entries.forEach { l ->
                    ChoiceChip(if (isHebrew) l.nameHe else l.nameEn, level == l) { level = l }
                }
            }
            Text(s.recordHint, style = MaterialTheme.typography.bodyMedium, color = KidColors.Ink.copy(alpha = 0.75f))
            // `custom` and `version` are read so the list refreshes after edits.
            val targets = remember(level, custom, version) { vm.targets(level) }
            targets.forEach { target ->
                TargetRow(
                    target = target,
                    enabled = target.id !in disabled,
                    recordingText = recording,
                    hasRecording = { vm.hasRecording(it) },
                    onEnabled = { vm.setEnabled(target.id, it) },
                    onRecord = vm::toggleRecording,
                    onPlay = vm::play,
                    onDelete = vm::deleteRecording,
                    onRemove = if (target.custom) ({ vm.removeCustom(target.id) }) else null,
                )
            }
            AddWordForm(level) { word, syllables, emoji -> vm.addWord(level, word, syllables, emoji) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TargetRow(
    target: PracticeTarget,
    enabled: Boolean,
    recordingText: String?,
    hasRecording: (String) -> Boolean,
    onEnabled: (Boolean) -> Unit,
    onRecord: (String) -> Unit,
    onPlay: (String) -> Unit,
    onDelete: (String) -> Unit,
    onRemove: (() -> Unit)?,
) {
    Surface(color = Color.White, shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(target.emoji, fontSize = 28.sp)
                Spacer(Modifier.width(8.dp))
                Rtl { HebrewText(target.word, style = MaterialTheme.typography.titleLarge, forceNikud = true) }
                Spacer(Modifier.weight(1f))
                if (onRemove != null) {
                    BouncyCard(Color(0xFFFFE3E3), onRemove, Modifier.size(36.dp), CircleShape) { Text("✖", fontSize = 14.sp) }
                    Spacer(Modifier.width(8.dp))
                }
                Switch(enabled, onEnabled, colors = SwitchDefaults.colors(checkedTrackColor = KidColors.Leaf))
            }
            // One recording per syllable plus one for the whole word.
            val texts = (target.syllables + target.word).distinct()
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                texts.forEach { text ->
                    val isRec = recordingText == text
                    val has = hasRecording(text)
                    Surface(color = Color(0xFFF1F3F8), shape = RoundedCornerShape(50)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) {
                            Rtl { HebrewText(text, style = MaterialTheme.typography.titleMedium, forceNikud = true) }
                            Spacer(Modifier.width(4.dp))
                            SmallIcon(if (isRec) "⏹" else "🔴") { onRecord(text) }
                            SmallIcon("▶️") { onPlay(text) }
                            if (has) SmallIcon("🗑") { onDelete(text) }
                            if (has) Text("✓", color = KidColors.Leaf)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallIcon(icon: String, onClick: () -> Unit) {
    BouncyCard(Color.Transparent, onClick, Modifier.size(36.dp), CircleShape) { Text(icon, fontSize = 18.sp) }
}

@Composable
private fun AddWordForm(level: PracticeLevel, onAdd: (String, String, String) -> Unit) {
    val s = LocalStrings.current
    var word by remember { mutableStateOf("") }
    var syllables by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("") }
    Section("➕ ${s.addWord}") {
        Rtl {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(word, { word = it }, label = { Text(s.wordLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (level != PracticeLevel.SYLLABLES) {
                    OutlinedTextField(syllables, { syllables = it }, label = { Text(s.syllablesLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(emoji, { emoji = it.take(4) }, label = { Text("🙂 emoji") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }
        KidButton(s.save, {
            onAdd(word, syllables, emoji)
            word = ""; syllables = ""; emoji = ""
        }, color = KidColors.Leaf)
    }
}
