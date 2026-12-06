package com.collingstudio.control.domain.repository

import com.collingstudio.control.domain.model.*
import kotlinx.coroutines.flow.Flow

interface SystemRepository {
    fun device(): DeviceInfo
    fun memory(): MemoryInfo?
    fun storage(): StorageInfo?
    fun battery(): Flow<BatteryInfo?>
    fun batterySnapshot(): BatteryInfo?
    /** CPU used by this app's process, as % of total CPU capacity. Null until enough time has elapsed. */
    fun processCpuPercent(): Float?
    fun resetCpuSampler()
    fun appHeapBytes(): Long
    suspend fun storageCategories(info: StorageInfo?): List<StorageCategory>
    suspend fun launchableApps(): List<AppEntry>
    fun hasMediaPermission(): Boolean
}
