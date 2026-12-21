package com.alihan.zman.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Z {
    val Bg = Color(0xFF0F172A)
    val Bg2 = Color(0xFF131C33)
    val Card = Color(0xFF1E293B)
    val Card2 = Color(0xFF263449)
    val Line = Color(0xFF334155)
    val Mint = Color(0xFF34D399)
    val MintDark = Color(0xFF059669)
    val Violet = Color(0xFF818CF8)
    val VioletDark = Color(0xFF4F46E5)
    val Coral = Color(0xFFF87171)
    val CoralDark = Color(0xFFDC2626)
    val Gold = Color(0xFFFBBF24)
    val GoldDark = Color(0xFFD97706)
    val Sky = Color(0xFF38BDF8)
    val SkyDark = Color(0xFF0284C7)
    val Blue = Color(0xFF3B82F6)
    val BlueDark = Color(0xFF1D4ED8)
    val Text = Color(0xFFF1F5F9)
    val Sub = Color(0xFF94A3B8)
    val Locked = Color(0xFF253047)
    val LockedDark = Color(0xFF1A2236)
}

@Composable
fun ZTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Z.Mint, secondary = Z.Violet, background = Z.Bg, surface = Z.Card,
            onPrimary = Z.Bg, onBackground = Z.Text, onSurface = Z.Text, error = Z.Coral,
        ),
        typography = Typography(
            bodyLarge = TextStyle(fontSize = 16.sp, color = Z.Text),
            bodyMedium = TextStyle(fontSize = 14.sp, color = Z.Text),
        ),
        content = content,
    )
}

val BgBrush = Brush.verticalGradient(listOf(Color(0xFF14203D), Z.Bg, Z.Bg))

@Composable
fun ChunkyButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Z.Blue,
    dark: Color = Z.BlueDark,
    textColor: Color = Color.White,
    enabled: Boolean = true,
    height: Dp = 56.dp,
    onClick: () -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val depth = 5.dp
    val offset by animateFloatAsState(if (pressed && enabled) depth.value else 0f, tween(60), label = "press")
    val top = if (enabled) color else Z.Locked
    val bottom = if (enabled) dark else Z.LockedDark
    Box(
        modifier
            .height(height + depth)
            .clickable(interactionSource = src, indication = null, enabled = enabled) {
                com.alihan.zman.engine.Sfx.tap(); onClick()
            }
    ) {
        Box(
            Modifier.fillMaxWidth().height(height).align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(18.dp)).background(bottom)
        )
        Box(
            Modifier.fillMaxWidth().height(height).offset(y = offset.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(top.copy(alpha = 1f), top))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text, color = if (enabled) textColor else Z.Sub, fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp, letterSpacing = 1.sp, textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    color: Color = Z.Card,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val m = modifier.clip(RoundedCornerShape(24.dp))
        .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.95f), color.copy(alpha = 0.8f))))
        .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(24.dp))
    Column(
        (if (onClick != null) m.clickable { onClick() } else m).padding(18.dp),
        content = content,
    )
}

@Composable
fun StatChip(emoji: String, value: String, color: Color) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(emoji, fontSize = 16.sp)
        Spacer(Modifier.width(6.dp))
        Text(value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
    }
}

@Composable
fun ProgressRing(progress: Float, size: Dp, stroke: Dp, color: Color, content: @Composable () -> Unit) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(800), label = "ring")
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = stroke.toPx()
            drawArc(Z.Line, 0f, 360f, false, topLeft = Offset(s / 2, s / 2),
                size = Size(this.size.width - s, this.size.height - s), style = Stroke(s))
            drawArc(Brush.sweepGradient(listOf(color, color.copy(alpha = 0.6f), color)), -90f, 360f * p, false,
                topLeft = Offset(s / 2, s / 2), size = Size(this.size.width - s, this.size.height - s),
                style = Stroke(s, cap = StrokeCap.Round))
        }
        content()
    }
}

@Composable
fun GradientBar(progress: Float, modifier: Modifier = Modifier, colors: List<Color> = listOf(Z.Mint, Z.Sky)) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(450), label = "bar")
    Box(modifier.height(16.dp).clip(RoundedCornerShape(50)).background(Z.Line)) {
        Box(
            Modifier.fillMaxHeight().fillMaxWidth(p).clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(colors))
        ) {
            Box(
                Modifier.padding(horizontal = 8.dp, vertical = 3.dp).fillMaxWidth().height(4.dp)
                    .clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.3f))
            )
        }
    }
}

@Composable
fun SpeakerButton(size: Dp = 64.dp, color: Color = Z.Sky, dark: Color = Z.SkyDark, emoji: String = "🔊", onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val off by animateFloatAsState(if (pressed) 4f else 0f, tween(60), label = "sp")
    Box(Modifier.size(size + 4.dp).clickable(interactionSource = src, indication = null) { onClick() }) {
        Box(Modifier.size(size).align(Alignment.BottomCenter).clip(RoundedCornerShape(18.dp)).background(dark))
        Box(
            Modifier.size(size).offset(y = off.dp).clip(RoundedCornerShape(18.dp)).background(color),
            contentAlignment = Alignment.Center,
        ) { Text(emoji, fontSize = (size.value * 0.42f).sp) }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier, color = Z.Text, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
}

@Composable
fun Pill(text: String, color: Color) {
    Text(
        text, color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun Dot(color: Color, size: Dp = 8.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(color))
}
