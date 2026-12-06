package com.collingstudio.control.feature.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.collingstudio.control.colApp
import com.collingstudio.control.domain.model.AccentChoice
import com.collingstudio.control.domain.model.AppSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val store = colApp.settingsStore
    val settings: StateFlow<AppSettings> = store.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun setRefresh(ms: Long) = viewModelScope.launch { store.setRefreshMs(ms) }
    fun setDark(v: Boolean) = viewModelScope.launch { store.setDarkTheme(v) }
    fun setAccent(a: AccentChoice) = viewModelScope.launch { store.setAccent(a) }
    fun setBinary(v: Boolean) = viewModelScope.launch { store.setBinaryUnits(v) }
}
