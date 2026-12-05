package com.learnspeak.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.learnspeak.ui.theme.KidColors
import kotlinx.coroutines.launch

/** Swallows every touch so content underneath an overlay can't be tapped. */
fun Modifier.blockTouches(): Modifier = pointerInput(Unit) { detectTapGestures { } }

/**
 * A button that only fires after being held for [holdMillis] — easy for a grown-up,
 * unlikely to be triggered by a quick tap from a child.
 */
@Composable
fun HoldToOpenButton(
    label: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    holdMillis: Int = 1500,
) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val currentOnOpen by rememberUpdatedState(onOpen)

    Surface(
        color = KidColors.Cloud,
        shape = RoundedCornerShape(50),
        shadowElevation = 4.dp,
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures(onPress = {
                val job = scope.launch {
                    progress.animateTo(1f, tween(holdMillis, easing = LinearEasing))
                    currentOnOpen()
                    progress.snapTo(0f)
                }
                tryAwaitRelease()
                if (job.isActive) {
                    job.cancel()
                    scope.launch { progress.animateTo(0f, tween(200)) }
                }
            })
        },
    ) {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { progress.value },
                    modifier = Modifier.size(28.dp),
                    color = KidColors.Grape,
                    trackColor = KidColors.Sky,
                )
                Text("🔒", style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, color = KidColors.Ink)
        }
    }
}
