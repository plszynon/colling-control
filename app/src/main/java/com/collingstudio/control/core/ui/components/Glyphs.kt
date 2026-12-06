package com.collingstudio.control.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.collingstudio.control.core.ui.theme.col

enum class Glyph { HOME, MONITOR, BATTERY, STORAGE, SETTINGS, APPS, DIAGNOSTICS, BACK, SEARCH, SHARE, BOLT, CHEVRON, DEVICE }

/** Custom hand-drawn icon set (24 x 24 grid) – no icon library needed. */
@Composable
fun GlyphIcon(glyph: Glyph, modifier: Modifier = Modifier, tint: Color = col.text, iconSize: Dp = 24.dp) {
    Canvas(modifier.size(iconSize)) {
        val s = this.size.minDimension / 24f
        val st = Stroke(width = 1.9f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun o(x: Float, y: Float) = Offset(x * s, y * s)
        fun poly(vararg p: Float) {
            val path = Path()
            path.moveTo(p[0] * s, p[1] * s)
            var i = 2
            while (i < p.size) { path.lineTo(p[i] * s, p[i + 1] * s); i += 2 }
            drawPath(path, tint, style = st)
        }
        when (glyph) {
            Glyph.HOME -> {
                poly(3.5f, 11f, 12f, 4f, 20.5f, 11f)
                poly(6f, 9.5f, 6f, 20f, 18f, 20f, 18f, 9.5f)
            }
            Glyph.MONITOR -> poly(2f, 12f, 7f, 12f, 10f, 5f, 14f, 19f, 17f, 12f, 22f, 12f)
            Glyph.BATTERY -> {
                drawRoundRect(tint, topLeft = o(2f, 7f), size = Size(18f * s, 10f * s), cornerRadius = CornerRadius(2.5f * s), style = st)
                poly(22f, 10.5f, 22f, 13.5f)
                drawRoundRect(tint, topLeft = o(4.8f, 9.8f), size = Size(7f * s, 4.4f * s), cornerRadius = CornerRadius(1f * s))
            }
            Glyph.STORAGE -> listOf(3.5f, 9.5f, 15.5f).forEach { y ->
                drawRoundRect(tint, topLeft = o(3f, y), size = Size(18f * s, 5f * s), cornerRadius = CornerRadius(2f * s), style = st)
                drawCircle(tint, radius = 0.9f * s, center = o(7f, y + 2.5f))
            }
            Glyph.SETTINGS -> listOf(6f to 9f, 12f to 15f, 18f to 8f).forEach { (y, kx) ->
                poly(4f, y, 20f, y)
                drawCircle(tint, radius = 2.6f * s, center = o(kx, y))
            }
            Glyph.APPS -> listOf(4f to 4f, 13f to 4f, 4f to 13f, 13f to 13f).forEach { (x, y) ->
                drawRoundRect(tint, topLeft = o(x, y), size = Size(7f * s, 7f * s), cornerRadius = CornerRadius(2f * s), style = st)
            }
            Glyph.DIAGNOSTICS -> {
                drawCircle(tint, radius = 9f * s, center = o(12f, 12f), style = st)
                poly(7.8f, 12.4f, 10.8f, 15.4f, 16.4f, 9.2f)
            }
            Glyph.BACK -> poly(15f, 5f, 8f, 12f, 15f, 19f)
            Glyph.CHEVRON -> poly(9f, 5f, 16f, 12f, 9f, 19f)
            Glyph.SEARCH -> {
                drawCircle(tint, radius = 6f * s, center = o(10.5f, 10.5f), style = st)
                poly(15f, 15f, 20f, 20f)
            }
            Glyph.SHARE -> {
                poly(12f, 15f, 12f, 4f)
                poly(8f, 8f, 12f, 4f, 16f, 8f)
                poly(5f, 12f, 5f, 20f, 19f, 20f, 19f, 12f)
            }
            Glyph.BOLT -> {
                val path = Path()
                path.moveTo(13f * s, 2f * s); path.lineTo(5f * s, 13.5f * s); path.lineTo(11f * s, 13.5f * s)
                path.lineTo(10f * s, 22f * s); path.lineTo(19f * s, 10f * s); path.lineTo(13f * s, 10f * s)
                path.close()
                drawPath(path, tint)
            }
            Glyph.DEVICE -> {
                drawRoundRect(tint, topLeft = o(6f, 2f), size = Size(12f * s, 20f * s), cornerRadius = CornerRadius(3f * s), style = st)
                poly(10f, 18.5f, 14f, 18.5f)
            }
        }
    }
}
