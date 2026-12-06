package com.collingstudio.control.feature.battery

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.collingstudio.control.core.ui.components.*
import com.collingstudio.control.core.ui.theme.*
import java.util.Locale

@Composable
fun BatteryScreen(vm: BatteryViewModel = viewModel()) {
    val b by vm.battery.collectAsStateWithLifecycle()
    val info = b

    ScreenColumn {
        Column {
            Text("Battery Center", color = col.text, style = ColType.title)
            Body("Values reported by Android.")
        }

        ColCard(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                if (info == null) {
                    CircularProgressIndicator(color = col.accent, strokeWidth = 3.dp)
                } else {
                    Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
                        if (info.isCharging) ChargePulse()
                        RingGauge(
                            fraction = (info.levelPercent ?: 0) / 100f,
                            modifier = Modifier.size(200.dp),
                            strokeWidth = 16.dp,
                            full = true,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (info.isCharging) GlyphIcon(Glyph.BOLT, tint = col.accent, iconSize = 22.dp)
                                if (info.levelPercent != null) BigNumber("${info.levelPercent}", "%", color = col.text, size = 52.sp)
                                else UnavailableText()
                                Label(info.statusText, color = if (info.isCharging) col.accent else col.textSecondary)
                            }
                        }
                    }
                }
            }
        }

        if (info != null) {
            ColCard(Modifier.fillMaxWidth()) {
                Label("Details")
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    KeyValueRow("Status", info.statusText)
                    KeyValueRow("Charging source", info.sourceText ?: "Unavailable")
                    val t = info.temperatureC
                    KeyValueRow(
                        "Temperature",
                        t?.let { String.format(Locale.US, "%.1f °C", it) } ?: "Unavailable",
                        valueColor = if (t != null && t >= 45f) Warning else col.text,
                    )
                    KeyValueRow("Technology", info.technology ?: "Unavailable")
                    KeyValueRow("Health (Android-reported)", info.healthText ?: "Unavailable")
                    KeyValueRow("Voltage", info.voltageMv?.let { "$it mV" } ?: "Unavailable")
                }
            }
            NoteCard("Battery capacity, wear and cycle count are not exposed by public Android APIs, so they are not shown instead of being estimated.")
        }
    }
}

/** Expanding ring behind the gauge; only composed while charging. */
@Composable
private fun ChargePulse() {
    val accent = col.accent
    val t = rememberInfiniteTransition(label = "charge")
    val p by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart), label = "chargeP")
    Canvas(Modifier.fillMaxSize()) {
        val base = size.minDimension / 2f * 0.87f
        val r = base + (size.minDimension / 2f - base) * p
        drawCircle(accent.copy(alpha = 0.35f * (1f - p)), radius = r, style = Stroke(2.dp.toPx()))
    }
}
