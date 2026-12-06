package com.collingstudio.control.data.system

import android.app.ActivityManager
import android.content.Context
import com.collingstudio.control.domain.model.MemoryInfo

class MemoryInfoProvider(private val context: Context) {
    fun read(): MemoryInfo? = runCatching {
        val am = context.getSystemService(ActivityManager::class.java) ?: return null
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        MemoryInfo(mi.totalMem, mi.availMem, mi.lowMemory)
    }.getOrNull()

    fun appHeapBytes(): Long {
        val rt = Runtime.getRuntime()
        return rt.totalMemory() - rt.freeMemory()
    }
}
