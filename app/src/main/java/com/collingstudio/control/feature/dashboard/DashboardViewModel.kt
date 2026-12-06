package com.collingstudio.control.feature.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.collingstudio.control.colApp
import com.collingstudio.control.core.util.ticker
import com.collingstudio.control.domain.model.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*

data class DashboardState(
    val memory: MemoryInfo?,
    val storage: StorageInfo?,
    val battery: BatteryInfo?,
    val needsAttention: Boolean,
)

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = colApp.repository
    val device: DeviceInfo = repo.device()

    val state: StateFlow<DashboardState?> = colApp.settingsStore.settings
        .map { it.refreshMs }
        .distinctUntilChanged()
        .flatMapLatest { ms ->
            combine(repo.battery(), ticker(ms)) { battery, _ ->
                val mem = repo.memory()
                val st = repo.storage()
                val attention = (mem?.lowMemory == true) ||
                    (st != null && st.freeFraction < 0.10f) ||
                    ((battery?.temperatureC ?: 0f) >= 45f)
                DashboardState(mem, st, battery, attention)
            }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
