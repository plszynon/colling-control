package com.collingstudio.control.feature.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.collingstudio.control.BuildConfig
import com.collingstudio.control.core.ui.components.*
import com.collingstudio.control.core.ui.theme.*
import com.collingstudio.control.domain.model.AccentChoice

@Composable
fun SettingsScreen(vm: SettingsViewModel = viewModel()) {
    val s by vm.settings.collectAsStateWithLifecycle()
    var showLicenses by remember { mutableStateOf(false) }
    val intervals = listOf(1000L, 2000L, 5000L)

    ScreenColumn {
        Column {
            Text("Settings", color = col.text, style = ColType.title)
            Body("Stored only on this device.")
        }

        SectionLabel("General")
        ColCard(Modifier.fillMaxWidth()) {
            Text("Refresh interval", color = col.text, style = ColType.bodyStrong)
            Text("How often live data is read while a screen is open.", color = col.textSecondary, style = ColType.small)
            Spacer(Modifier.height(10.dp))
            ChipRow(intervals.map { "${it / 1000}s" }, intervals.indexOf(s.refreshMs)) { vm.setRefresh(intervals[it]) }
            Spacer(Modifier.height(18.dp))
            Text("Display units", color = col.text, style = ColType.bodyStrong)
            Text("Binary uses GiB (1024), decimal uses GB (1000).", color = col.textSecondary, style = ColType.small)
            Spacer(Modifier.height(10.dp))
            ChipRow(listOf("GiB (binary)", "GB (decimal)"), if (s.binaryUnits) 0 else 1) { vm.setBinary(it == 0) }
        }

        SectionLabel("Appearance")
        ColCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Dark theme", color = col.text, style = ColType.bodyStrong)
                    Text("Black and red is the Colling look.", color = col.textSecondary, style = ColType.small)
                }
                Switch(
                    checked = s.darkTheme, onCheckedChange = { vm.setDark(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White, checkedTrackColor = col.accent,
                        uncheckedThumbColor = col.textSecondary, uncheckedTrackColor = col.elevated, uncheckedBorderColor = col.border,
                    ),
                )
            }
            Spacer(Modifier.height(18.dp))
            Text("Red accent color", color = col.text, style = ColType.bodyStrong)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                AccentChoice.values().forEach { a ->
                    val selected = a == s.accent
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(accentColor(a))
                                .border(if (selected) 3.dp else 1.dp, if (selected) col.text else col.border, CircleShape)
                                .clickable { vm.setAccent(a) },
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(a.label, color = if (selected) col.text else col.textSecondary, style = ColType.small)
                    }
                }
            }
        }

        SectionLabel("About")
        ColCard(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KeyValueRow("Application", "Colling Control")
                KeyValueRow("Version", BuildConfig.VERSION_NAME)
                KeyValueRow("Developer", "Colling Studio")
            }
            Spacer(Modifier.height(12.dp))
            Text("\"Your device. Your data. Your control.\"", color = col.accent, style = ColType.small)
        }

        ColCard(Modifier.fillMaxWidth()) {
            Text("Privacy", color = col.text, style = ColType.bodyStrong)
            Spacer(Modifier.height(6.dp))
            Body("No account, no ads, no analytics and no internet permission. Everything is read and kept on your device.")
            Spacer(Modifier.height(12.dp))
            Text("Permissions", color = col.text, style = ColType.bodyStrong)
            Spacer(Modifier.height(6.dp))
            Body("Media read access is optional. It is only used in Storage Analyzer to add up file sizes for images, videos, audio and downloads. Without it, those categories are shown as unavailable.")
        }

        ColCard(Modifier.fillMaxWidth(), onClick = { showLicenses = !showLicenses }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Open-source licenses", color = col.text, style = ColType.bodyStrong, modifier = Modifier.weight(1f))
                Text(if (showLicenses) "HIDE" else "SHOW", color = col.accent, style = ColType.label)
            }
            AnimatedVisibility(showLicenses) {
                Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "Kotlin & kotlinx.coroutines – Apache 2.0",
                        "AndroidX (Core, Activity, Lifecycle, Navigation, DataStore) – Apache 2.0",
                        "Jetpack Compose & Material 3 – Apache 2.0",
                    ).forEach { Body(it) }
                }
            }
        }

        Column(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Label("COLLING STUDIO • CONTROL")
        }
    }
}

@Composable
private fun ChipRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            val shape = RoundedCornerShape(12.dp)
            Box(
                Modifier.weight(1f).height(40.dp).clip(shape)
                    .background(if (on) col.accent else col.elevated)
                    .border(1.dp, if (on) Color.Transparent else col.border, shape)
                    .clickable { onSelect(i) },
                contentAlignment = Alignment.Center,
            ) {
                Text(label, color = if (on) Color.White else col.text, style = ColType.bodyStrong)
            }
        }
    }
}
