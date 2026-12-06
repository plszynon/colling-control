package com.collingstudio.control.feature.apps

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.collingstudio.control.colApp
import com.collingstudio.control.domain.model.AppEntry
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppsViewModel(app: Application) : AndroidViewModel(app) {
    private val all = MutableStateFlow<List<AppEntry>>(emptyList())
    val loading = MutableStateFlow(true)
    val query = MutableStateFlow("")

    val apps: StateFlow<List<AppEntry>> = combine(all, query) { list, q ->
        val t = q.trim()
        if (t.isEmpty()) list else list.filter { it.label.contains(t, true) || it.packageName.contains(t, true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val total: StateFlow<Int> = all.map { it.size }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    init {
        viewModelScope.launch {
            all.value = colApp.repository.launchableApps()
            loading.value = false
        }
    }
}
