package com.collingstudio.control.core.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.collingstudio.control.core.ui.theme.*

// ───────────────────────── Text helpers ─────────────────────────

@Composable
fun Label(text: String, modifier: Modifier = Modifier, color: Color = col.textSecondary) =
    Text(text.uppercase(), modifier, color = color, style = ColType.label)

@Composable
fun Body(text: String, modifier: Modifier = Modifier, color: Color = col.textSecondary) =
    Text(text, modifier, color = color, style = ColType.body)

@Composable
fun BigNumber(value: String, unit: String? = null, modifier: Modifier = Modifier, color: Color = col.text, size: TextUnit = 34.sp) {
    Row(modifier, verticalAlignment = Alignment.Bottom) {
        Text(value, color = color, style = ColType.display.copy(fontSize = size))
        if (unit != null) Text(unit, Modifier.padding(start = 4.dp, bottom = 5.dp), color = col.textSecondary, style = ColType.unit)
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 3.dp, height = 16.dp).clip(RoundedCornerShape(50)).background(col.accent))
        Spacer(Modifier.width(10.dp))
        Text(text, color = col.text, style = ColType.section)
    }
}

// ───────────────────────── Layout ─────────────────────────

@Composable
fun ScreenColumn(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxSize()
            .background(col.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content,
    )
}

@Composable
fun ScreenHeader(title: String, subtitle: String, onBack: (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(col.card).border(1.dp, col.border, CircleShape).clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) { GlyphIcon(Glyph.BACK, iconSize = 20.dp) }
            Spacer(Modifier.width(14.dp))
        }
        Column {
            Text(title, color = col.text, style = ColType.title)
            Text(subtitle, color = col.textSecondary, style = ColType.body)
        }
    }
}

@Composable
fun ColCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    elevated: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, tween(120), label = "cardScale")
    var m = modifier.scale(scale).clip(shape).background(if (elevated) col.elevated else col.card).border(1.dp, col.border, shape)
    if (onClick != null) m = m.clickable(interactionSource = interaction, indication = null, onClick = onClick)
    Column(m.padding(16.dp), content = content)
}

@Composable
fun KeyValueRow(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = col.text) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = col.textSecondary, style = ColType.body)
        Spacer(Modifier.width(12.dp))
        Text(value, color = valueColor, style = ColType.bodyStrong, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun NoteCard(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(col.background2).border(1.dp, col.border, RoundedCornerShape(14.dp)).padding(12.dp),
    ) {
        Box(Modifier.padding(top = 2.dp).size(width = 3.dp, height = 28.dp).clip(RoundedCornerShape(50)).background(col.textSecondary))
        Spacer(Modifier.width(10.dp))
        Text(text, color = col.textSecondary, style = ColType.small)
    }
}

@Composable
fun UnavailableText(text: String = "Unavailable") = Text(text, color = col.textSecondary, style = ColType.bodyStrong)

@Composable
fun StatusPill(text: String, color: Color, modifier: Modifier = Modifier, dot: Boolean = true) {
    Row(
        modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dot) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = color, style = ColType.label.copy(fontSize = 10.sp))
    }
}

@Composable
fun ColButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    enabled: Boolean = true,
    height: Dp = 50.dp,
) {
    val shape = RoundedCornerShape(16.dp)
    val bg = when {
        !filled -> Color.Transparent
        enabled -> col.accent
        else -> col.border
    }
    Box(
        modifier.height(height).clip(shape).background(bg)
            .border(1.dp, if (filled) Color.Transparent else col.border, shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (filled) Color.White else col.text, style = ColType.button)
    }
}

// ───────────────────────── Brand ─────────────────────────

@Composable
fun BrandMark(modifier: Modifier = Modifier, markSize: Dp = 40.dp) {
    val accent = col.accent
    val bg = col.card
    val border = col.border
    Canvas(modifier.size(markSize)) {
        val w = size.minDimension
        drawRoundRect(bg, cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.3f))
        drawRoundRect(border, cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.3f), style = Stroke(1.dp.toPx()))
        val sw = w * 0.11f
        val inset = w * 0.27f
        drawArc(accent, startAngle = 45f, sweepAngle = 270f, useCenter = false, topLeft = Offset(inset, inset),
            size = Size(w - inset * 2, w - inset * 2), style = Stroke(sw, cap = StrokeCap.Round))
        drawCircle(Color.White, radius = w * 0.06f, center = center)
    }
}

// ───────────────────────── Progress & charts ─────────────────────────

@Composable
fun RingGauge(
    fraction: Float,
    modifier: Modifier = Modifier.size(100.dp),
    strokeWidth: Dp = 10.dp,
    full: Boolean = false,
    color: Color = col.accent,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val animated by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(800, easing = FastOutSlowInEasing), label = "ring")
    val track = col.border
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = strokeWidth.toPx()
            val topLeft = Offset(sw / 2, sw / 2)
            val arcSize = Size(size.width - sw, size.height - sw)
            val start = if (full) -90f else 135f
            val sweep = if (full) 360f else 270f
            drawArc(track, start, sweep, false, topLeft, arcSize, style = Stroke(sw, cap = StrokeCap.Round))
            if (animated > 0.003f) {
                drawArc(color, start, sweep * animated, false, topLeft, arcSize, style = Stroke(sw, cap = StrokeCap.Round))
            }
        }
        content()
    }
}

@Composable
fun UsageBar(fraction: Float, modifier: Modifier = Modifier, height: Dp = 12.dp, color: Color = col.accent) {
    val a by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(800, easing = FastOutSlowInEasing), label = "bar")
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).background(col.border)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(a).clip(RoundedCornerShape(50)).background(color))
    }
}

class BarSegment(val fraction: Float, val color: Color)

@Composable
fun SegmentedBar(segments: List<BarSegment>, modifier: Modifier = Modifier, height: Dp = 14.dp) {
    val track = col.border
    Canvas(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50))) {
        drawRect(track)
        var x = 0f
        segments.forEach { seg ->
            val w = (seg.fraction.coerceIn(0f, 1f)) * size.width
            if (w > 0f) drawRect(seg.color, topLeft = Offset(x, 0f), size = Size(w, size.height))
            x += w
        }
    }
}

/** Newest value is drawn at the right edge; each update slides smoothly in. */
@Composable
fun LineChart(
    values: List<Float>,
    tick: Int,
    modifier: Modifier = Modifier,
    maxValue: Float = 100f,
    window: Int = 60,
    height: Dp = 140.dp,
) {
    val line = col.accent
    val grid = col.border
    val bg = col.background2
    val shift = remember { Animatable(0f) }
    LaunchedEffect(tick) {
        shift.snapTo(1f)
        shift.animateTo(0f, tween(500, easing = LinearOutSlowInEasing))
    }
    Canvas(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(14.dp)).background(bg)) {
        val w = size.width
        val h = size.height
        for (i in 1..3) {
            val y = h * i / 4f
            drawLine(grid, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
        }
        if (values.size < 2) return@Canvas
        val step = w / (window - 1)
        val off = shift.value * step
        val pad = 6.dp.toPx()
        fun x(i: Int) = w - (values.size - 1 - i) * step + off
        fun y(v: Float) = h - pad - (v / maxValue).coerceIn(0f, 1f) * (h - pad * 2)
        val path = Path().apply {
            moveTo(x(0), y(values[0]))
            for (i in 1 until values.size) {
                val cx = (x(i - 1) + x(i)) / 2f
                cubicTo(cx, y(values[i - 1]), cx, y(values[i]), x(i), y(values[i]))
            }
        }
        val fill = Path().apply {
            addPath(path)
            lineTo(x(values.size - 1), h)
            lineTo(x(0), h)
            close()
        }
        drawPath(fill, Brush.verticalGradient(listOf(line.copy(alpha = 0.28f), Color.Transparent)))
        drawPath(path, line, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun PulseDot(color: Color = col.accent, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "pulseDot")
    val a by t.animateFloat(0.35f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulseDotA")
    Box(modifier.size(8.dp).clip(CircleShape).background(color.copy(alpha = a)))
}
