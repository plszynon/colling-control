package com.collingstudio.control

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.collingstudio.control.data.preferences.SettingsStore
import com.collingstudio.control.data.repository.SystemRepositoryImpl
import com.collingstudio.control.domain.repository.SystemRepository

class ColApplication : Application() {
    val settingsStore: SettingsStore by lazy { SettingsStore(this) }
    val repository: SystemRepository by lazy { SystemRepositoryImpl(this) }
}

val AndroidViewModel.colApp: ColApplication get() = getApplication()
