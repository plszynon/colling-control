package com.collingstudio.control.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.collingstudio.control.core.navigation.Routes
import com.collingstudio.control.core.ui.components.*
import com.collingstudio.control.core.ui.theme.*
import com.collingstudio.control.core.util.bytesText
import com.collingstudio.control.core.util.percentText
import com.collingstudio.control.domain.model.*

@Composable
fun HomeScreen(onOpen: (String) -> Unit, vm: DashboardViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val s = state
    ScreenColumn {
        // Branding
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrandMark()
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Label("Colling Studio", color = col.accent)
                Text("COLLING CONTROL", color = col.text, style = ColType.section)
                Label("System Monitor")
            }
            if (s != null) {
                if (s.needsAttention) StatusPill("ATTENTION", Warning) else StatusPill("ALL NORMAL", Success)
            }
        }
        Body("${vm.device.manufacturer} ${vm.device.model}")

        Column {
            Text("Device Overview", color = col.text, style = ColType.title)
            Body("Your device at a glance.")
        }

        if (s == null) {
            Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = col.accent, strokeWidth = 3.dp)
            }
        } else {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RamCard(s.memory, Modifier.weight(1f).fillMaxHeight())
                BatteryCard(s.battery, Modifier.weight(1f).fillMaxHeight())
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StorageCard(s.storage, Modifier.weight(1f).fillMaxHeight())
                DeviceCard(vm.device, Modifier.weight(1f).fillMaxHeight())
            }
        }

        SectionLabel("Quick Access")
        QuickItem(Glyph.MONITOR, "System Monitor", "Live RAM and app CPU charts") { onOpen(Routes.MONITOR) }
        QuickItem(Glyph.BATTERY, "Battery Center", "Level, charging, temperature") { onOpen(Routes.BATTERY) }
        QuickItem(Glyph.STORAGE, "Storage Analyzer", "Usage and file categories") { onOpen(Routes.STORAGE) }
        QuickItem(Glyph.DIAGNOSTICS, "Device Diagnostics", "Run real, supported checks") { onOpen(Routes.DIAGNOSTICS) }
        QuickItem(Glyph.APPS, "App Manager", "Open apps and their settings") { onOpen(Routes.APPS) }

        Column(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Label("COLLING STUDIO • CONTROL")
            Spacer(Modifier.height(4.dp))
            Text("CONTROL YOUR DEVICE.", color = col.accent, style = ColType.label, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = col.textSecondary, style = ColType.small)
        Text(value, color = col.text, style = ColType.small.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
    }
}

@Composable
private fun GaugeCard(
    title: String,
    fraction: Float?,
    centerText: String,
    stats: List<Pair<String, String>>,
    modifier: Modifier,
) {
    ColCard(modifier) {
        Label(title)
        Spacer(Modifier.height(12.dp))
        RingGauge(
            fraction ?: 0f,
            Modifier.size(92.dp).align(Alignment.CenterHorizontally),
            strokeWidth = 9.dp,
        ) {
            Text(centerText, color = if (fraction == null) col.textSecondary else col.text, style = ColType.section)
        }
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            stats.forEach { MiniStat(it.first, it.second) }
        }
    }
}

@Composable
private fun RamCard(m: MemoryInfo?, modifier: Modifier) {
    if (m == null) {
        GaugeCard("RAM", null, "N/A", listOf("Status" to "Unavailable"), modifier)
    } else {
        GaugeCard(
            "RAM", m.usedFraction, percentText(m.usedFraction),
            listOf("Total" to bytesText(m.totalBytes), "Used" to bytesText(m.usedBytes), "Free" to bytesText(m.availableBytes)),
            modifier,
        )
    }
}

@Composable
private fun StorageCard(s: StorageInfo?, modifier: Modifier) {
    if (s == null) {
        GaugeCard("STORAGE", null, "N/A", listOf("Status" to "Unavailable"), modifier)
    } else {
        GaugeCard(
            "STORAGE", s.usedFraction, percentText(s.usedFraction),
            listOf("Total" to bytesText(s.totalBytes), "Used" to bytesText(s.usedBytes), "Free" to bytesText(s.freeBytes)),
            modifier,
        )
    }
}

@Composable
private fun BatteryCard(b: BatteryInfo?, modifier: Modifier) {
    val level = b?.levelPercent
    GaugeCard(
        "BATTERY",
        level?.let { it / 100f },
        level?.let { "$it%" } ?: "N/A",
        listOf(
            "Status" to (b?.statusText ?: "Unavailable"),
            "Temp" to (b?.temperatureC?.let { "%.1f °C".format(it) } ?: "Unavailable"),
        ),
        modifier,
    )
}

@Composable
private fun DeviceCard(d: DeviceInfo, modifier: Modifier) {
    ColCard(modifier) {
        Label("DEVICE")
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(col.accent.copy(alpha = 0.14f)).align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center,
        ) { GlyphIcon(Glyph.DEVICE, tint = col.accent) }
        Spacer(Modifier.height(14.dp))
        Text("Android ${d.androidVersion}", color = col.text, style = ColType.section, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            MiniStat("Maker", d.manufacturer)
            MiniStat("Model", d.model)
            MiniStat("API", d.sdkInt.toString())
        }
    }
}

@Composable
private fun QuickItem(glyph: Glyph, title: String, subtitle: String, onClick: () -> Unit) {
    ColCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(col.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) { GlyphIcon(glyph, tint = col.accent) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = col.text, style = ColType.bodyStrong)
                Text(subtitle, color = col.textSecondary, style = ColType.small)
            }
            GlyphIcon(Glyph.CHEVRON, tint = col.textSecondary, iconSize = 18.dp)
        }
    }
}
