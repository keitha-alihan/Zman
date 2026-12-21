package com.alihan.zman.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class Mood { HAPPY, CHEER, SAD, THINK, TALK, ANGRY, SMUG }

/** Zumi — Zman's little mint dragon. Drawn fully in code. */
@Composable
fun Mascot(size: Dp, mood: Mood = Mood.HAPPY, modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "mascot")
    val bob by inf.animateFloat(
        0f, 1f, infiniteRepeatable(tween(if (mood == Mood.CHEER) 420 else 1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val blinkT by inf.animateFloat(
        0f, 1f, infiniteRepeatable(keyframes { durationMillis = 3600; 0f at 0; 0f at 3300; 1f at 3420; 0f at 3560 }),
        label = "blink"
    )
    val talk by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(180), RepeatMode.Reverse), label = "talk")
    val wing by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(if (mood == Mood.CHEER) 200 else 900), RepeatMode.Reverse), label = "wing")

    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val jump = if (mood == Mood.CHEER) -h * 0.08f * bob else -h * 0.025f * bob
        val shake = if (mood == Mood.ANGRY) (talk - 0.5f) * w * 0.03f else 0f
        val squash = if (mood == Mood.SAD) 0.96f else 1f

        // shadow
        val shadowScale = 1f - (-jump / h) * 2f
        drawOval(
            Color.Black.copy(alpha = 0.28f),
            topLeft = Offset(w * (0.5f - 0.27f * shadowScale), h * 0.9f),
            size = Size(w * 0.54f * shadowScale, h * 0.07f)
        )

        translate(shake, jump) {
            val cx = w * 0.5f
            val cy = h * 0.56f
            val r = w * 0.32f

            // tail
            val tail = Path().apply {
                moveTo(cx + r * 0.7f, cy + r * 0.5f)
                quadraticBezierTo(cx + r * 1.45f, cy + r * 0.55f, cx + r * 1.3f, cy - r * 0.05f)
                quadraticBezierTo(cx + r * 1.2f, cy + r * 0.35f, cx + r * 0.75f, cy + r * 0.2f)
                close()
            }
            drawPath(tail, Z.MintDark)

            // wings
            rotate(-20f + wing * 12f, Offset(cx - r * 0.85f, cy - r * 0.1f)) {
                drawOval(Z.Violet, Offset(cx - r * 1.35f, cy - r * 0.45f), Size(r * 0.7f, r * 0.45f))
            }
            rotate(20f - wing * 12f, Offset(cx + r * 0.85f, cy - r * 0.1f)) {
                drawOval(Z.Violet, Offset(cx + r * 0.65f, cy - r * 0.45f), Size(r * 0.7f, r * 0.45f))
            }

            // horns
            fun horn(sign: Float) {
                val p = Path().apply {
                    moveTo(cx + sign * r * 0.38f, cy - r * 0.78f)
                    quadraticBezierTo(cx + sign * r * 0.62f, cy - r * 1.35f, cx + sign * r * 0.72f, cy - r * 1.28f)
                    quadraticBezierTo(cx + sign * r * 0.68f, cy - r * 0.95f, cx + sign * r * 0.66f, cy - r * 0.62f)
                    close()
                }
                drawPath(p, Brush.verticalGradient(listOf(Color(0xFFFFE08A), Z.Gold, Z.GoldDark)))
            }
            horn(-1f); horn(1f)

            // feet
            drawOval(Z.MintDark, Offset(cx - r * 0.62f, cy + r * 0.82f), Size(r * 0.5f, r * 0.3f))
            drawOval(Z.MintDark, Offset(cx + r * 0.12f, cy + r * 0.82f), Size(r * 0.5f, r * 0.3f))

            // body
            drawOval(
                Brush.radialGradient(
                    listOf(Color(0xFF9CFFD9), Z.Mint, Z.MintDark),
                    center = Offset(cx - r * 0.35f, cy - r * 0.45f), radius = r * 1.6f
                ),
                topLeft = Offset(cx - r, cy - r * squash),
                size = Size(r * 2, r * 2 * squash)
            )
            // belly
            drawOval(Color(0xFFEAFFF6), Offset(cx - r * 0.55f, cy + r * 0.05f), Size(r * 1.1f, r * 0.8f))
            for (i in 0..2) {
                drawArc(Color(0x3322B383), 200f, 140f, false,
                    topLeft = Offset(cx - r * 0.35f, cy + r * (0.18f + i * 0.18f)), size = Size(r * 0.7f, r * 0.25f),
                    style = Stroke(r * 0.04f, cap = StrokeCap.Round))
            }

            if (mood == Mood.ANGRY) {
                drawOval(Color(0x55FF2D2D), topLeft = Offset(cx - r, cy - r), size = Size(r * 2, r * 1.1f))
                // steam
                for (k in 0..2) {
                    val sx = cx + (k - 1) * r * 0.9f
                    val sy = cy - r * (1.35f + 0.25f * ((bob + k * 0.33f) % 1f))
                    drawCircle(Color.White.copy(alpha = 0.35f * (1f - (bob + k * 0.33f) % 1f)), r * (0.12f + 0.08f * ((bob + k * 0.33f) % 1f)), Offset(sx, sy))
                }
            }

            // spikes on head
            for (i in -1..1) {
                val sx = cx + i * r * 0.22f
                val p = Path().apply {
                    moveTo(sx - r * 0.1f, cy - r * 0.95f)
                    lineTo(sx, cy - r * 1.16f)
                    lineTo(sx + r * 0.1f, cy - r * 0.95f)
                    close()
                }
                drawPath(p, Z.Violet)
            }

            // eyes
            val blink = if (blinkT > 0.5f) 0.1f else 1f
            val eyeY = cy - r * 0.25f
            fun eye(ex: Float) {
                if (mood == Mood.CHEER) {
                    drawArc(Color(0xFF1B1E3A), 200f, 140f, false,
                        topLeft = Offset(ex - r * 0.22f, eyeY - r * 0.12f), size = Size(r * 0.44f, r * 0.36f),
                        style = Stroke(r * 0.09f, cap = StrokeCap.Round))
                    return
                }
                val lid = when (mood) { Mood.SMUG -> 0.6f; Mood.ANGRY -> 0.7f; else -> 1f }
                val eh = r * 0.46f * blink * lid
                drawOval(Color.White, Offset(ex - r * 0.21f, eyeY - eh / 2), Size(r * 0.42f, eh))
                if (blink > 0.5f) {
                    val look = if (mood == Mood.THINK) Offset(r * 0.06f, -r * 0.08f) else Offset(r * 0.02f, r * 0.03f)
                    drawCircle(Color(0xFF1B1E3A), r * 0.13f, Offset(ex + look.x, eyeY + look.y))
                    drawCircle(Color.White, r * 0.045f, Offset(ex + look.x + r * 0.05f, eyeY + look.y - r * 0.05f))
                }
                if (mood == Mood.SAD) {
                    drawLine(Color(0xFF1B1E3A), Offset(ex - r * 0.2f, eyeY - r * 0.3f), Offset(ex + r * 0.15f, eyeY - r * 0.36f), r * 0.06f, StrokeCap.Round)
                }
            }
            eye(cx - r * 0.32f); eye(cx + r * 0.32f)

            // brows
            val bc = Color(0xFF1B1E3A)
            val bw = r * 0.075f
            when (mood) {
                Mood.ANGRY -> {
                    drawLine(bc, Offset(cx - r * 0.58f, eyeY - r * 0.42f), Offset(cx - r * 0.12f, eyeY - r * 0.24f), bw * 1.3f, StrokeCap.Round)
                    drawLine(bc, Offset(cx + r * 0.58f, eyeY - r * 0.42f), Offset(cx + r * 0.12f, eyeY - r * 0.24f), bw * 1.3f, StrokeCap.Round)
                }
                Mood.SMUG, Mood.HAPPY, Mood.TALK -> {
                    drawLine(bc, Offset(cx - r * 0.55f, eyeY - r * 0.36f), Offset(cx - r * 0.14f, eyeY - r * 0.3f), bw, StrokeCap.Round)
                    drawLine(bc, Offset(cx + r * 0.55f, eyeY - r * 0.46f), Offset(cx + r * 0.14f, eyeY - r * 0.32f), bw, StrokeCap.Round)
                }
                Mood.THINK -> {
                    drawLine(bc, Offset(cx - r * 0.55f, eyeY - r * 0.4f), Offset(cx - r * 0.14f, eyeY - r * 0.4f), bw, StrokeCap.Round)
                    drawLine(bc, Offset(cx + r * 0.55f, eyeY - r * 0.5f), Offset(cx + r * 0.14f, eyeY - r * 0.36f), bw, StrokeCap.Round)
                }
                else -> {}
            }

            // cheeks
            drawOval(Z.Coral.copy(alpha = 0.45f), Offset(cx - r * 0.78f, cy - r * 0.02f), Size(r * 0.28f, r * 0.16f))
            drawOval(Z.Coral.copy(alpha = 0.45f), Offset(cx + r * 0.5f, cy - r * 0.02f), Size(r * 0.28f, r * 0.16f))

            // mouth
            val my = cy + r * 0.05f
            when (mood) {
                Mood.SAD -> drawArc(Color(0xFF1B1E3A), 200f, 140f, false,
                    topLeft = Offset(cx - r * 0.18f, my), size = Size(r * 0.36f, r * 0.2f),
                    style = Stroke(r * 0.06f, cap = StrokeCap.Round))
                Mood.CHEER -> {
                    drawArc(Color(0xFF1B1E3A), 0f, 180f, true, topLeft = Offset(cx - r * 0.22f, my - r * 0.1f), size = Size(r * 0.44f, r * 0.36f))
                    drawArc(Z.Coral, 20f, 140f, true, topLeft = Offset(cx - r * 0.13f, my + r * 0.05f), size = Size(r * 0.26f, r * 0.2f))
                }
                Mood.TALK -> {
                    val o = 0.08f + 0.14f * talk
                    drawOval(Color(0xFF1B1E3A), Offset(cx - r * 0.12f, my - r * 0.02f), Size(r * 0.24f, r * o * 1.4f))
                }
                Mood.THINK -> drawLine(Color(0xFF1B1E3A), Offset(cx - r * 0.1f, my + r * 0.06f), Offset(cx + r * 0.12f, my + r * 0.03f), r * 0.06f, StrokeCap.Round)
                Mood.ANGRY -> {
                    drawRoundRect(Color(0xFF1B1E3A), Offset(cx - r * 0.24f, my - r * 0.02f), Size(r * 0.48f, r * (0.16f + 0.06f * talk)),
                        androidx.compose.ui.geometry.CornerRadius(r * 0.06f))
                    drawRect(Color.White, Offset(cx - r * 0.2f, my + r * 0.01f), Size(r * 0.4f, r * 0.05f))
                }
                Mood.SMUG -> {
                    val sm = Path().apply {
                        moveTo(cx - r * 0.18f, my + r * 0.06f)
                        quadraticBezierTo(cx + r * 0.05f, my + r * 0.14f, cx + r * 0.24f, my - r * 0.04f)
                    }
                    drawPath(sm, Color(0xFF1B1E3A), style = Stroke(r * 0.065f, cap = StrokeCap.Round))
                }
                Mood.HAPPY -> drawArc(Color(0xFF1B1E3A), 20f, 140f, false,
                    topLeft = Offset(cx - r * 0.2f, my - r * 0.12f), size = Size(r * 0.4f, r * 0.26f),
                    style = Stroke(r * 0.065f, cap = StrokeCap.Round))
            }

            // body shine
            drawOval(Color.White.copy(alpha = 0.25f), Offset(cx - r * 0.72f, cy - r * 0.78f), Size(r * 0.35f, r * 0.2f))
        }
    }
}

@Composable
fun SpeechBubble(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(18.dp)).background(Z.Card2)
            .border(1.dp, Z.Line, RoundedCornerShape(18.dp)).padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(text, color = Z.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun MascotSays(text: String, mood: Mood = Mood.HAPPY, size: Dp = 96.dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Mascot(size, mood)
        Spacer(Modifier.width(8.dp))
        SpeechBubble(text)
    }
}

/** Celebration confetti burst. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val pieces = remember {
        val r = Random(7)
        List(70) {
            floatArrayOf(r.nextFloat(), r.nextFloat() * -0.6f, 0.4f + r.nextFloat() * 0.8f, r.nextFloat() * 360f, r.nextInt(5).toFloat(), r.nextFloat() * 2f - 1f)
        }
    }
    val colors = listOf(Z.Mint, Z.Violet, Z.Coral, Z.Gold, Z.Sky)
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) { anim.animateTo(1f, tween(3200, easing = LinearEasing)) }
    Canvas(modifier) {
        val t = anim.value
        pieces.forEach { p ->
            val x = (p[0] + p[5] * 0.15f * sin(t * 6f + p[3])) * size.width
            val y = (p[1] + t * p[2] * 1.6f) * size.height
            if (y < size.height && y > -20f) {
                rotate(p[3] + t * 720f * p[5], Offset(x, y)) {
                    drawRect(colors[p[4].toInt()].copy(alpha = (1.2f - t).coerceIn(0f, 1f)), Offset(x - 6f, y - 10f), Size(12f, 20f))
                }
            }
        }
    }
}

/** Animated starry sparkles background element */
@Composable
fun Sparkles(modifier: Modifier = Modifier, count: Int = 24) {
    val stars = remember { val r = Random(3); List(count) { Triple(r.nextFloat(), r.nextFloat(), r.nextFloat()) } }
    val inf = rememberInfiniteTransition(label = "spark")
    val t by inf.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "t")
    Canvas(modifier) {
        stars.forEach { (x, y, ph) ->
            val a = 0.08f + 0.22f * ((sin(t + ph * 6f) + 1f) / 2f)
            drawCircle(Color.White.copy(alpha = a), 1.5f + ph * 2f, Offset(x * size.width, y * size.height))
        }
    }
}

