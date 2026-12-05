package com.learnspeak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnspeak.ui.LocalStrings
import com.learnspeak.ui.components.BouncyCard
import com.learnspeak.ui.components.HoldToOpenButton
import com.learnspeak.ui.components.Mascot
import com.learnspeak.ui.components.StarBadge
import com.learnspeak.ui.theme.KidColors

private data class HomeTile(
    val title: String,
    val subtitle: String?,
    val emoji: String,
    val color: Color,
    val badge: String? = null,
    val onClick: () -> Unit,
)

@Composable
fun HomeScreen(
    stars: Int,
    onBack: () -> Unit,
    onAlephBet: () -> Unit,
    onWordBuilder: () -> Unit,
    onPictureMatch: () -> Unit,
    onNikudLab: () -> Unit,
    onTracing: () -> Unit,
    onStickers: () -> Unit,
    onParentZone: () -> Unit,
) {
    val s = LocalStrings.current
    val tiles = listOf(
        HomeTile(s.alephBet, s.alephBetSub, "🏝️", KidColors.Coral, onClick = onAlephBet),
        HomeTile(s.wordBuilder, s.wordBuilderSub, "🧩", KidColors.Ocean, onClick = onWordBuilder),
        HomeTile(s.pictureMatch, s.pictureMatchSub, "🖼️", KidColors.Leaf, onClick = onPictureMatch),
        HomeTile(s.nikudLab, null, "🧪", KidColors.Grape, onClick = onNikudLab),
        HomeTile(s.tracing, null, "✏️", KidColors.Peach, badge = s.comingSoon, onClick = onTracing),
        HomeTile(s.stickers, null, "🌟", KidColors.Sunshine, onClick = onStickers),
    )
    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFBFE6FF), KidColors.Sky, Color(0xFFFFF4D6))))
            .safeDrawingPadding()
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(2) }) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    BouncyCard(KidColors.Cloud, onBack, Modifier.size(56.dp), androidx.compose.foundation.shape.CircleShape) {
                        val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
                        Text(if (rtl) "➡️" else "⬅️", fontSize = 26.sp)
                    }
                    Mascot(size = 84)
                    Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                        Text(s.appName, style = MaterialTheme.typography.headlineMedium, color = KidColors.Ink)
                        Text(s.hello, style = MaterialTheme.typography.titleMedium, color = KidColors.Ink)
                    }
                    StarBadge(stars)
                }
            }
            items(tiles.size) { i ->
                val t = tiles[i]
                BouncyCard(t.color, t.onClick, Modifier.fillMaxWidth().aspectRatio(0.95f)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(10.dp)) {
                        Text(t.emoji, fontSize = 56.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(t.title, style = MaterialTheme.typography.titleLarge, color = Color.White, textAlign = TextAlign.Center)
                        if (t.subtitle != null) {
                            Text(t.subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White, textAlign = TextAlign.Center)
                        }
                        if (t.badge != null) {
                            Surface(color = Color.White, shape = RoundedCornerShape(50)) {
                                Text(t.badge, style = MaterialTheme.typography.labelMedium, color = t.color,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
