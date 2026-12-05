package com.learnspeak.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.learnspeak.resources.Res
import com.learnspeak.resources.rubik
import org.jetbrains.compose.resources.Font

object KidColors {
    val Sky = Color(0xFFE8F6FF)
    val Sunshine = Color(0xFFFFC93C)
    val Coral = Color(0xFFFF6B6B)
    val Mint = Color(0xFF4ECDC4)
    val Grape = Color(0xFF8E7DFF)
    val Leaf = Color(0xFF6BCB77)
    val Ocean = Color(0xFF4D96FF)
    val Peach = Color(0xFFFFA36C)
    val Ink = Color(0xFF2D3047)
    val Cloud = Color(0xFFFFFFFF)

    /** Cheerful rotating palette for tiles, letters and bubbles. */
    val playful = listOf(Coral, Ocean, Leaf, Grape, Peach, Mint, Sunshine)
    fun pick(index: Int) = playful[((index % playful.size) + playful.size) % playful.size]
}

private val KidShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp),
)

@Composable
fun kidFontFamily(): FontFamily = FontFamily(
    Font(Res.font.rubik, FontWeight.Normal),
    Font(Res.font.rubik, FontWeight.Medium),
    Font(Res.font.rubik, FontWeight.Bold),
)

@Composable
fun LearnSpeakTheme(content: @Composable () -> Unit) {
    val family = kidFontFamily()
    // Generous line height so nikud above and below letters is never clipped.
    fun style(size: Int, weight: FontWeight = FontWeight.Medium) =
        TextStyle(fontFamily = family, fontSize = size.sp, lineHeight = 1.5.em, fontWeight = weight)

    val typography = Typography(
        displayLarge = style(96, FontWeight.Bold),
        displayMedium = style(64, FontWeight.Bold),
        displaySmall = style(44, FontWeight.Bold),
        headlineLarge = style(34, FontWeight.Bold),
        headlineMedium = style(28, FontWeight.Bold),
        headlineSmall = style(24, FontWeight.Bold),
        titleLarge = style(22, FontWeight.Bold),
        titleMedium = style(19),
        titleSmall = style(17),
        bodyLarge = style(18, FontWeight.Normal),
        bodyMedium = style(16, FontWeight.Normal),
        bodySmall = style(14, FontWeight.Normal),
        labelLarge = style(18),
        labelMedium = style(15),
        labelSmall = style(13),
    )

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = KidColors.Ocean,
            onPrimary = Color.White,
            secondary = KidColors.Coral,
            tertiary = KidColors.Leaf,
            background = KidColors.Sky,
            surface = KidColors.Cloud,
            onBackground = KidColors.Ink,
            onSurface = KidColors.Ink,
        ),
        typography = typography,
        shapes = KidShapes,
        content = content,
    )
}
