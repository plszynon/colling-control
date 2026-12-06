package com.collingstudio.control.feature.storage

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.collingstudio.control.colApp
import com.collingstudio.control.domain.model.StorageCategory
import com.collingstudio.control.domain.model.StorageInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class StorageUiState(
    val info: StorageInfo? = null,
    val categories: List<StorageCategory> = emptyList(),
    val loading: Boolean = true,
    val mediaGranted: Boolean = false,
)

class StorageViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = colApp.repository
    private val _state = MutableStateFlow(StorageUiState())
    val state: StateFlow<StorageUiState> = _state.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true)
            val info = withContext(Dispatchers.Default) { repo.storage() }
            val cats = repo.storageCategories(info)
            _state.value = StorageUiState(info, cats, loading = false, mediaGranted = repo.hasMediaPermission())
        }
    }
}
