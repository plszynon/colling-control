package com.collingstudio.control.feature.monitor

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.collingstudio.control.core.ui.components.*
import com.collingstudio.control.core.ui.theme.*
import com.collingstudio.control.core.util.bytesText
import com.collingstudio.control.core.util.percentText
import java.util.Locale

@Composable
fun MonitorScreen(vm: MonitorViewModel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val refresh by vm.refreshMs.collectAsStateWithLifecycle()
    val d = vm.device

    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("System Monitor", color = col.text, style = ColType.title)
                Body("Live data, updated while this screen is open.")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                PulseDot()
                Spacer(Modifier.width(6.dp))
                Label("Live • ${refresh / 1000}s")
            }
        }

        // RAM
        ColCard(Modifier.fillMaxWidth()) {
            Label("Memory (RAM)")
            Spacer(Modifier.height(12.dp))
            val m = s.memory
            if (m == null) {
                UnavailableText("RAM information is unavailable on this device.")
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RingGauge(m.usedFraction, Modifier.size(104.dp), strokeWidth = 10.dp) {
                        Text(percentText(m.usedFraction), color = col.text, style = ColType.section)
                    }
                    Spacer(Modifier.width(20.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KeyValueRow("Total", bytesText(m.totalBytes))
                        KeyValueRow("Used", bytesText(m.usedBytes))
                        KeyValueRow("Available", bytesText(m.availableBytes))
                        KeyValueRow("Low memory", if (m.lowMemory) "Yes" else "No", valueColor = if (m.lowMemory) Warning else Success)
                    }
                }
                Spacer(Modifier.height(16.dp))
                LineChart(s.ramHistory, s.tick, maxValue = 100f, window = MonitorViewModel.WINDOW)
                Spacer(Modifier.height(6.dp))
                Body("RAM used (%) – last ${MonitorViewModel.WINDOW} samples")
            }
        }

        // App CPU
        ColCard(Modifier.fillMaxWidth()) {
            Label("CPU – this app's process")
            Spacer(Modifier.height(8.dp))
            val cpu = s.cpuNow
            if (cpu == null) BigNumber("…", color = col.textSecondary) else BigNumber(String.format(Locale.US, "%.1f", cpu), "%", color = col.accent)
            Spacer(Modifier.height(12.dp))
            LineChart(s.cpuHistory, s.tick, maxValue = maxOf(10f, (s.cpuHistory.maxOrNull() ?: 0f) * 1.3f), window = MonitorViewModel.WINDOW)
            Spacer(Modifier.height(10.dp))
            KeyValueRow("App heap in use", bytesText(s.appHeapBytes))
            Spacer(Modifier.height(10.dp))
            NoteCard("This is the CPU used by Colling Control itself, as a share of all cores. It is not the total device CPU usage.")
        }

        // CPU info
        ColCard(Modifier.fillMaxWidth()) {
            Label("CPU information")
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                KeyValueRow("Cores", d.cores.toString())
                KeyValueRow("Architecture", d.primaryAbi.ifBlank { "Unavailable" })
                KeyValueRow("Hardware", d.hardware.ifBlank { "Unavailable" })
                KeyValueRow("SoC", d.soc ?: "Unavailable")
                KeyValueRow("Device-wide CPU usage", "Unavailable", valueColor = col.textSecondary)
            }
            Spacer(Modifier.height(10.dp))
            NoteCard("Since Android 8, apps cannot read device-wide CPU usage or other apps' usage, so it is not shown rather than faked.")
        }
    }
}
