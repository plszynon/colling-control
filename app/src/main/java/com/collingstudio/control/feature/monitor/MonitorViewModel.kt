package com.collingstudio.control.feature.monitor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.collingstudio.control.colApp
import com.collingstudio.control.core.util.ticker
import com.collingstudio.control.domain.model.DeviceInfo
import com.collingstudio.control.domain.model.MemoryInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

data class MonitorState(
    val memory: MemoryInfo? = null,
    val ramHistory: List<Float> = emptyList(),
    val cpuNow: Float? = null,
    val cpuHistory: List<Float> = emptyList(),
    val appHeapBytes: Long = 0L,
    val tick: Int = 0,
)

@OptIn(ExperimentalCoroutinesApi::class)
class MonitorViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = colApp.repository
    val device: DeviceInfo = repo.device()
    val refreshMs: StateFlow<Long> = colApp.settingsStore.settings.map { it.refreshMs }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 2000L)

    val state: StateFlow<MonitorState> = colApp.settingsStore.settings
        .map { it.refreshMs }
        .distinctUntilChanged()
        .flatMapLatest { ms ->
            repo.resetCpuSampler()
            ticker(ms)
        }
        .scan(MonitorState()) { acc, _ ->
            val mem = repo.memory()
            val cpu = repo.processCpuPercent()
            acc.copy(
                memory = mem,
                ramHistory = if (mem != null) (acc.ramHistory + mem.usedFraction * 100f).takeLast(WINDOW) else acc.ramHistory,
                cpuNow = cpu ?: acc.cpuNow,
                cpuHistory = if (cpu != null) (acc.cpuHistory + cpu).takeLast(WINDOW) else acc.cpuHistory,
                appHeapBytes = repo.appHeapBytes(),
                tick = acc.tick + 1,
            )
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MonitorState())

    companion object { const val WINDOW = 60 }
}
