package com.learnspeak.ui.machines

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import com.learnspeak.practice.Machine
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** High-contrast, friendly machine colours on a calm background. */
object MachineColors {
    val Yellow = Color(0xFFFFC21A)
    val Orange = Color(0xFFFF8A3D)
    val Green = Color(0xFF4CAF50)
    val Red = Color(0xFFE85D5D)
    val Dark = Color(0xFF2D3047)
    val Steel = Color(0xFF9AA3B5)
    val Glass = Color(0xFFBDE6FF)
    val Sand = Color(0xFFE9C46A)
    val Crate = Color(0xFFB5763C)
}

/**
 * Every machine is drawn in a 100 x 70 grid, scaled by [u] (= width / 100) from [o].
 * [action] (0..1) is the machine's "doing something" amount: the dump bed tilt, the excavator
 * arm, the loader bucket, the crane hook height, or the tractor's puff.
 */
@Composable
fun MachineView(machine: Machine, action: Float, modifier: Modifier = Modifier, crateLabel: String? = null) {
    Canvas(modifier.aspectRatio(100f / 70f)) {
        val u = size.width / 100f
        when (machine) {
            Machine.DUMP_TRUCK -> drawDumpTruck(Offset.Zero, u, action)
            Machine.TRACTOR -> drawTractor(Offset.Zero, u, action)
            Machine.CRANE -> drawCrane(Offset.Zero, u, hookUp = action, crate = crateLabel != null)
            Machine.EXCAVATOR -> drawExcavator(Offset.Zero, u, action)
            Machine.LOADER -> drawLoader(Offset.Zero, u, action)
        }
    }
}

private fun DrawScope.p(o: Offset, u: Float, x: Float, y: Float) = Offset(o.x + x * u, o.y + y * u)
private fun DrawScope.box(o: Offset, u: Float, x: Float, y: Float, w: Float, h: Float, color: Color, r: Float = 2f) =
    drawRoundRect(color, p(o, u, x, y), Size(w * u, h * u), CornerRadius(r * u, r * u))

private fun DrawScope.wheel(o: Offset, u: Float, x: Float, y: Float, r: Float) {
    drawCircle(MachineColors.Dark, r * u, p(o, u, x, y))
    drawCircle(MachineColors.Steel, r * 0.45f * u, p(o, u, x, y))
}

/** Dump truck facing left. [tilt] 0 = bed down, 1 = fully tipped (sand pours out the back). */
fun DrawScope.drawDumpTruck(o: Offset, u: Float, tilt: Float, loaded: Boolean = true) {
    box(o, u, 6f, 50f, 86f, 6f, MachineColors.Dark, 1f) // chassis
    box(o, u, 6f, 28f, 24f, 24f, MachineColors.Red, 4f) // cab
    box(o, u, 9f, 31f, 14f, 9f, MachineColors.Glass, 2f) // window
    // bed rotates around its back-bottom corner
    val pivot = p(o, u, 92f, 50f)
    rotate(degrees = tilt * 38f, pivot = pivot) {
        if (loaded && tilt < 0.5f) {
            drawOval(MachineColors.Sand, p(o, u, 36f, 18f), Size(52f * u, 16f * u))
        }
        box(o, u, 32f, 24f, 60f, 26f, MachineColors.Yellow, 3f)
        for (i in 0..3) box(o, u, 38f + i * 13f, 28f, 3f, 18f, MachineColors.Orange, 1f)
    }
    if (tilt > 0.35f) {
        // sand falling from the back
        val path = Path().apply {
            moveTo(o.x + 92f * u, o.y + 46f * u)
            lineTo(o.x + 99f * u, o.y + 62f * u)
            lineTo(o.x + 86f * u, o.y + 62f * u)
            close()
        }
        drawPath(path, MachineColors.Sand.copy(alpha = (tilt - 0.35f) / 0.65f))
    }
    wheel(o, u, 18f, 58f, 7f)
    wheel(o, u, 70f, 58f, 7f)
    wheel(o, u, 84f, 58f, 7f)
}

/** Tractor facing left. [puff] 0..1 animates exhaust smoke and a little bounce. */
fun DrawScope.drawTractor(o: Offset, u: Float, puff: Float) {
    val bounce = -sin(puff * 6.28f) * 1.5f
    translate(top = bounce * u) {
        box(o, u, 10f, 34f, 50f, 16f, MachineColors.Green, 4f) // hood
        box(o, u, 50f, 12f, 30f, 32f, MachineColors.Green, 3f) // cabin
        box(o, u, 54f, 16f, 22f, 14f, MachineColors.Glass, 2f)
        box(o, u, 47f, 9f, 36f, 5f, MachineColors.Dark, 2f) // roof
        box(o, u, 26f, 20f, 4f, 15f, MachineColors.Dark, 1f) // exhaust pipe
        if (puff > 0f) {
            for (i in 0..2) {
                val t = (puff + i * 0.25f) % 1f
                drawCircle(Color.White.copy(alpha = 0.8f * (1f - t)), (3f + t * 5f) * u, p(o, u, 28f - t * 6f, 16f - t * 14f))
            }
        }
    }
    wheel(o, u, 22f, 54f, 9f)
    wheel(o, u, 72f, 48f, 15f)
}

/**
 * Tower crane. [hookUp] 0 = hook down at the ground, 1 = hook up at the jib.
 * [crate] draws a crate on the hook; the caller can draw a picture on top of it.
 * Returns nothing; the hook position is [craneHookCenter].
 */
fun DrawScope.drawCrane(o: Offset, u: Float, hookUp: Float, crate: Boolean = true) {
    // mast with lattice
    box(o, u, 12f, 8f, 9f, 56f, MachineColors.Yellow, 1f)
    for (i in 0..6) {
        val y = 10f + i * 8f
        drawLine(MachineColors.Orange, p(o, u, 12f, y), p(o, u, 21f, y + 8f), 1.2f * u)
    }
    box(o, u, 2f, 4f, 96f, 4f, MachineColors.Yellow, 1f) // jib
    box(o, u, 2f, 8f, 9f, 7f, MachineColors.Steel, 1f) // counterweight
    box(o, u, 21f, 8f, 10f, 8f, MachineColors.Orange, 2f) // cab
    box(o, u, 23f, 10f, 6f, 4f, MachineColors.Glass, 1f)
    box(o, u, 6f, 62f, 22f, 4f, MachineColors.Dark, 1f) // base
    val hook = craneHookCenter(o, u, hookUp)
    drawLine(MachineColors.Dark, p(o, u, 78f, 8f), Offset(hook.x, hook.y - 6f * u), 0.8f * u)
    box(o, u, 74f, 7f, 8f, 3f, MachineColors.Dark, 1f) // trolley
    drawLine(MachineColors.Dark, Offset(hook.x, hook.y - 6f * u), Offset(hook.x, hook.y - 3f * u), 1.5f * u, StrokeCap.Round)
    if (crate) {
        drawRoundRect(MachineColors.Crate, Offset(hook.x - 9f * u, hook.y - 3f * u), Size(18f * u, 14f * u), CornerRadius(2f * u))
        drawLine(Color(0xFF8A5528), Offset(hook.x - 9f * u, hook.y - 3f * u), Offset(hook.x + 9f * u, hook.y + 11f * u), 1f * u)
        drawLine(Color(0xFF8A5528), Offset(hook.x + 9f * u, hook.y - 3f * u), Offset(hook.x - 9f * u, hook.y + 11f * u), 1f * u)
    }
}

/** Centre-top of the crate hanging from the crane for a given [hookUp]. */
fun craneHookCenter(o: Offset, u: Float, hookUp: Float): Offset {
    val y = 48f - hookUp * 32f
    return Offset(o.x + 78f * u, o.y + y * u)
}

/** Excavator facing left with arm and bucket. [dig] 0 = bucket down, 1 = arm raised. */
fun DrawScope.drawExcavator(o: Offset, u: Float, dig: Float) {
    box(o, u, 30f, 54f, 56f, 10f, MachineColors.Dark, 5f) // tracks
    for (i in 0..4) drawCircle(MachineColors.Steel, 2.5f * u, p(o, u, 36f + i * 11f, 59f))
    box(o, u, 34f, 34f, 48f, 20f, MachineColors.Yellow, 3f) // body
    box(o, u, 36f, 20f, 18f, 16f, MachineColors.Yellow, 3f) // cab
    box(o, u, 38f, 22f, 12f, 9f, MachineColors.Glass, 2f)
    // boom from the body towards the front (left)
    val pivot = p(o, u, 38f, 40f)
    val boomAngle = (200f + dig * 35f) * (PI.toFloat() / 180f)
    val elbow = Offset(pivot.x + cos(boomAngle) * 26f * u, pivot.y + sin(boomAngle) * 26f * u)
    val stickAngle = (110f - dig * 40f) * (PI.toFloat() / 180f)
    val tip = Offset(elbow.x + cos(stickAngle) * 18f * u, elbow.y + sin(stickAngle) * 18f * u)
    drawLine(MachineColors.Orange, pivot, elbow, 4.5f * u, StrokeCap.Round)
    drawLine(MachineColors.Orange, elbow, tip, 3.5f * u, StrokeCap.Round)
    val bucket = Path().apply {
        moveTo(tip.x - 1f * u, tip.y - 3f * u)
        lineTo(tip.x + 6f * u, tip.y + 2f * u)
        lineTo(tip.x - 1f * u, tip.y + 7f * u)
        lineTo(tip.x - 6f * u, tip.y + 2f * u)
        close()
    }
    drawPath(bucket, MachineColors.Dark)
    if (dig > 0.6f) drawCircle(MachineColors.Sand, 3f * u, Offset(tip.x, tip.y - 2f * u))
}

/** Front loader (שופל) facing left. [lift] 0 = bucket on the ground, 1 = bucket raised. */
fun DrawScope.drawLoader(o: Offset, u: Float, lift: Float) {
    box(o, u, 30f, 34f, 52f, 18f, MachineColors.Orange, 3f) // body
    box(o, u, 52f, 12f, 24f, 24f, MachineColors.Orange, 3f) // cab
    box(o, u, 55f, 15f, 17f, 12f, MachineColors.Glass, 2f)
    val armStart = p(o, u, 40f, 40f)
    val bucketY = 52f - lift * 28f
    val bucketPos = p(o, u, 16f, bucketY)
    drawLine(MachineColors.Dark, armStart, bucketPos, 3.5f * u, StrokeCap.Round)
    val bucket = Path().apply {
        moveTo(bucketPos.x + 2f * u, bucketPos.y - 6f * u)
        lineTo(bucketPos.x - 12f * u, bucketPos.y - 4f * u)
        lineTo(bucketPos.x - 12f * u, bucketPos.y + 6f * u)
        lineTo(bucketPos.x + 4f * u, bucketPos.y + 6f * u)
        close()
    }
    drawPath(bucket, MachineColors.Yellow)
    if (lift > 0.2f) drawOval(MachineColors.Sand, Offset(bucketPos.x - 11f * u, bucketPos.y - 9f * u), Size(13f * u, 6f * u))
    wheel(o, u, 40f, 54f, 10f)
    wheel(o, u, 72f, 54f, 10f)
}
