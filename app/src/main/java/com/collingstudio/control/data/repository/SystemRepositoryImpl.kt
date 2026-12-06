package com.collingstudio.control.data.repository

import android.content.Context
import com.collingstudio.control.data.system.*
import com.collingstudio.control.domain.model.*
import com.collingstudio.control.domain.repository.SystemRepository
import kotlinx.coroutines.flow.Flow

class SystemRepositoryImpl(context: Context) : SystemRepository {
    private val appContext = context.applicationContext
    private val system = SystemInfoProvider()
    private val memory = MemoryInfoProvider(appContext)
    private val storage = StorageInfoProvider(appContext)
    private val battery = BatteryInfoProvider(appContext)
    private val apps = AppInfoProvider(appContext)
    private val cpu = ProcessCpuSampler()

    override fun device() = system.device()
    override fun memory() = memory.read()
    override fun storage() = storage.totals()
    override fun battery(): Flow<BatteryInfo?> = battery.observe()
    override fun batterySnapshot() = battery.snapshot()
    override fun processCpuPercent() = cpu.sample()
    override fun resetCpuSampler() = cpu.reset()
    override fun appHeapBytes() = memory.appHeapBytes()
    override suspend fun storageCategories(info: StorageInfo?) = storage.categories(info, apps.apkBytes())
    override suspend fun launchableApps() = apps.launchableApps()
    override fun hasMediaPermission() = storage.hasMediaPermission()
}
