package com.learnspeak.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnspeak.domain.withoutNikud
import com.learnspeak.ui.LocalShowNikud
import com.learnspeak.ui.LocalStrings
import com.learnspeak.ui.theme.KidColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Forces right-to-left layout for Hebrew content regardless of the UI language. */
@Composable
fun Rtl(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, content = content)
}

/** Hebrew text that respects the parent's "show nikud" setting. */
@Composable
fun HebrewText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium,
    color: Color = Color.Unspecified,
    forceNikud: Boolean = false,
) {
    val shown = if (forceNikud || LocalShowNikud.current) text else text.withoutNikud()
    Text(shown, modifier = modifier, style = style, color = color, textAlign = TextAlign.Center)
}

/** A gentle sideways shake used instead of a "wrong!" buzzer. Changes to [trigger] start it. */
@Composable
fun Modifier.wobble(trigger: Int): Modifier {
    val offset = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            for (x in listOf(-18f, 18f, -12f, 12f, -6f, 0f)) offset.animateTo(x, tween(55))
        }
    }
    return this.graphicsLayer { translationX = offset.value }
}

/** Scales down a little while pressed, then springs back. */
@Composable
fun BouncyCard(
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = MaterialTheme.shapes.large,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.92f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    )
    Surface(
        color = color,
        shape = shape,
        shadowElevation = 6.dp,
        modifier = modifier
            .scale(scale)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, content = content)
    }
}

/** Screen frame with a big back button, a title and the star counter. */
@Composable
fun KidScaffold(
    title: String,
    stars: Int,
    onBack: (() -> Unit)?,
    background: Color = KidColors.Sky,
    /** Toddler-safe: the back button only works with a long press, so play isn't left by accident. */
    holdToExit: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize().background(background).safeDrawingPadding()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    // The arrow points "back" in the current reading direction.
                    val arrow = if (LocalLayoutDirection.current == LayoutDirection.Rtl) "➡️" else "⬅️"
                    if (holdToExit) {
                        Surface(
                            color = KidColors.Cloud.copy(alpha = 0.7f), shape = CircleShape,
                            modifier = Modifier.size(48.dp).pointerInput(onBack) {
                                detectTapGestures(onLongPress = { onBack() })
                            },
                        ) { Box(contentAlignment = Alignment.Center) { Text("🏠", fontSize = 22.sp) } }
                    } else {
                        BouncyCard(KidColors.Cloud, onBack, Modifier.size(56.dp), CircleShape) {
                            Text(arrow, fontSize = 26.sp)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                }
                Text(
                    title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = KidColors.Ink,
                    modifier = Modifier.weight(1f),
                )
                StarBadge(stars)
            }
            Box(Modifier.fillMaxSize(), content = content)
        }
    }
}

@Composable
fun StarBadge(stars: Int, modifier: Modifier = Modifier) {
    Surface(color = KidColors.Sunshine, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(
            "⭐ $stars",
            style = MaterialTheme.typography.titleLarge,
            color = KidColors.Ink,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )
    }
}

@Composable
fun KidButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = KidColors.Ocean,
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
        modifier = modifier,
    ) {
        Text(text, style = MaterialTheme.typography.titleLarge)
    }
}

/** The owl mascot, gently bobbing. */
@Composable
fun Mascot(modifier: Modifier = Modifier, size: Int = 96) {
    val transition = rememberInfiniteTransition()
    val bob by transition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    )
    Text("🦉", fontSize = size.sp, modifier = modifier.graphicsLayer { translationY = bob })
}

/** A burst of sparkles and stars. Re-plays whenever [trigger] changes to a value above 0. */
@Composable
fun Celebration(trigger: Int, modifier: Modifier = Modifier) {
    if (trigger <= 0) return
    val progress = remember(trigger) { Animatable(0f) }
    LaunchedEffect(trigger) { progress.animateTo(1f, tween(1200, easing = FastOutSlowInEasing)) }
    val p = progress.value
    if (p >= 1f) return
    val pieces = remember { listOf("✨", "⭐", "🎉", "🌟", "💫", "🎈", "✨", "⭐", "🌟", "🎊", "💖", "✨") }
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        pieces.forEachIndexed { i, emoji ->
            val angle = 2 * PI * i / pieces.size
            val distance = 40f + 380f * p
            Text(
                emoji,
                fontSize = 40.sp,
                modifier = Modifier
                    .graphicsLayer {
                        translationX = (cos(angle) * distance).toFloat()
                        translationY = (sin(angle) * distance).toFloat()
                        scaleX = 0.6f + p
                        scaleY = 0.6f + p
                        rotationZ = 360f * p
                    }
                    .alpha(1f - p),
            )
        }
    }
}

/** End-of-round card: stars earned, optional new sticker, play again / home. */
@Composable
fun RoundComplete(
    starsEarned: Int,
    newSticker: String?,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit,
) {
    val s = LocalStrings.current
    Box(Modifier.fillMaxSize().background(Color(0x99000000)).blockTouches(), contentAlignment = Alignment.Center) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = KidColors.Cloud, modifier = Modifier.padding(24.dp)) {
            Column(
                Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Mascot(size = 80)
                Text(s.greatJob, style = MaterialTheme.typography.headlineLarge, color = KidColors.Coral)
                Text(s.starsEarned(starsEarned), style = MaterialTheme.typography.titleLarge)
                if (newSticker != null) {
                    Text(s.newSticker, style = MaterialTheme.typography.titleMedium, color = KidColors.Grape)
                    Text(newSticker, fontSize = 64.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KidButton(s.playAgain, onPlayAgain, color = KidColors.Leaf)
                    KidButton(s.home, onHome, color = KidColors.Ocean)
                }
            }
        }
        Celebration(trigger = 1)
    }
}
