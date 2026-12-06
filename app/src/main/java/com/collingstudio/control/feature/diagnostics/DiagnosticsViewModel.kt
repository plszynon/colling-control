package com.collingstudio.control.feature.diagnostics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.collingstudio.control.colApp
import com.collingstudio.control.core.util.formatBytes
import com.collingstudio.control.core.util.percentText
import com.collingstudio.control.domain.model.DiagItem
import com.collingstudio.control.domain.model.DiagStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DiagnosticsState(
    val items: List<DiagItem> = emptyList(),
    val running: Boolean = false,
    val hasRun: Boolean = false,
)

class DiagnosticsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = colApp.repository
    private val _state = MutableStateFlow(DiagnosticsState())
    val state: StateFlow<DiagnosticsState> = _state.asStateFlow()

    fun start() {
        if (_state.value.running) return
        viewModelScope.launch {
            _state.value = DiagnosticsState(running = true)
            val binary = colApp.settingsStore.settings.first().binaryUnits
            val d = repo.device()
            val checks = listOf<suspend () -> DiagItem>(
                { DiagItem("Android version", DiagStatus.PASSED, "Android ${d.androidVersion} (API ${d.sdkInt})") },
                { DiagItem("Manufacturer & model", DiagStatus.AVAILABLE, "${d.manufacturer} ${d.model}") },
                {
                    val m = repo.memory()
                    when {
                        m == null -> DiagItem("RAM information", DiagStatus.UNAVAILABLE, "Android did not return memory data.")
                        m.lowMemory || m.usedFraction > 0.90f -> DiagItem(
                            "RAM information", DiagStatus.WARNING,
                            "${percentText(m.usedFraction)} used of ${formatBytes(m.totalBytes, binary)}. Memory is under pressure.",
                        )
                        else -> DiagItem(
                            "RAM information", DiagStatus.PASSED,
                            "${formatBytes(m.availableBytes, binary)} free of ${formatBytes(m.totalBytes, binary)}.",
                        )
                    }
                },
                {
                    val s = repo.storage()
                    when {
                        s == null -> DiagItem("Storage availability", DiagStatus.UNAVAILABLE, "Android did not return storage data.")
                        s.freeFraction < 0.10f -> DiagItem(
                            "Storage availability", DiagStatus.WARNING,
                            "Only ${formatBytes(s.freeBytes, binary)} free (${percentText(s.freeFraction)}).",
                        )
                        else -> DiagItem(
                            "Storage availability", DiagStatus.PASSED,
                            "${formatBytes(s.freeBytes, binary)} free of ${formatBytes(s.totalBytes, binary)}.",
                        )
                    }
                },
                {
                    val b = repo.batterySnapshot()
                    when {
                        b == null -> DiagItem("Battery information", DiagStatus.UNAVAILABLE, "Battery data could not be read.")
                        (b.temperatureC ?: 0f) >= 45f || b.healthText == "Overheat" -> DiagItem(
                            "Battery information", DiagStatus.WARNING,
                            "Battery is hot (${b.temperatureC ?: "?"} °C).",
                        )
                        else -> DiagItem(
                            "Battery information", DiagStatus.AVAILABLE,
                            "${b.levelPercent ?: "?"}% • ${b.statusText} • health reported: ${b.healthText ?: "unavailable"}.",
                        )
                    }
                },
                {
                    if (repo.hasMediaPermission()) DiagItem("Application permissions", DiagStatus.PASSED, "Optional media access is granted (used for storage categories).")
                    else DiagItem("Application permissions", DiagStatus.WARNING, "Optional media access is not granted. Storage categories will be limited.")
                },
                {
                    val n = repo.launchableApps().size
                    if (n > 0) DiagItem("App visibility", DiagStatus.AVAILABLE, "$n launchable apps visible to this app.")
                    else DiagItem("App visibility", DiagStatus.UNAVAILABLE, "No launchable apps are visible.")
                },
                { DiagItem("CPU information", DiagStatus.AVAILABLE, "${d.cores} cores • ${d.primaryAbi} • ${d.soc ?: d.hardware}") },
                { DiagItem("Device-wide CPU usage", DiagStatus.UNAVAILABLE, "Blocked for apps by Android 8 and later.") },
                { DiagItem("Battery capacity & cycles", DiagStatus.UNAVAILABLE, "Not exposed by public Android APIs.") },
            )
            for (check in checks) {
                delay(250) // lets the report build up visibly; the checks themselves are instant
                val item = runCatching { check() }.getOrElse {
                    DiagItem("Check failed", DiagStatus.WARNING, it.message ?: "Unknown error")
                }
                _state.value = _state.value.copy(items = _state.value.items + item)
            }
            _state.value = _state.value.copy(running = false, hasRun = true)
        }
    }

    fun reportText(): String {
        val d = repo.device()
        val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        return buildString {
            appendLine("COLLING CONTROL — DEVICE DIAGNOSTICS REPORT")
            appendLine("Colling Studio • CONTROL YOUR DEVICE.")
            appendLine("Generated: $date")
            appendLine("Device: ${d.manufacturer} ${d.model} (Android ${d.androidVersion}, API ${d.sdkInt})")
            appendLine("------------------------------------------")
            _state.value.items.forEach { appendLine("[${it.status.label}] ${it.title}: ${it.detail}") }
        }
    }
}
