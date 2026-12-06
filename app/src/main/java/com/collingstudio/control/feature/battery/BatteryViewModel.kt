package com.collingstudio.control.feature.battery

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.collingstudio.control.colApp
import com.collingstudio.control.domain.model.BatteryInfo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class BatteryViewModel(app: Application) : AndroidViewModel(app) {
    /** null until the first reading arrives. */
    val battery: StateFlow<BatteryInfo?> = colApp.repository.battery()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
