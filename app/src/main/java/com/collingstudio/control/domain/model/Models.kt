package com.collingstudio.control.domain.model

import androidx.compose.ui.graphics.ImageBitmap

data class MemoryInfo(
    val totalBytes: Long,
    val availableBytes: Long,
    val lowMemory: Boolean,
) {
    val usedBytes: Long get() = (totalBytes - availableBytes).coerceAtLeast(0)
    val usedFraction: Float get() = if (totalBytes > 0) usedBytes.toFloat() / totalBytes else 0f
}

data class StorageInfo(val totalBytes: Long, val freeBytes: Long) {
    val usedBytes: Long get() = (totalBytes - freeBytes).coerceAtLeast(0)
    val usedFraction: Float get() = if (totalBytes > 0) usedBytes.toFloat() / totalBytes else 0f
    val freeFraction: Float get() = if (totalBytes > 0) freeBytes.toFloat() / totalBytes else 0f
}

/** [bytes] == null means the value cannot be read (see [note]). */
data class StorageCategory(val name: String, val bytes: Long?, val note: String? = null)

data class BatteryInfo(
    val levelPercent: Int?,
    val isCharging: Boolean,
    val statusText: String,
    val healthText: String?,
    val temperatureC: Float?,
    val sourceText: String?,
    val technology: String?,
    val voltageMv: Int?,
)

data class DeviceInfo(
    val manufacturer: String,
    val model: String,
    val brand: String,
    val androidVersion: String,
    val sdkInt: Int,
    val hardware: String,
    val primaryAbi: String,
    val cores: Int,
    val soc: String?,
)

class AppEntry(val label: String, val packageName: String, val icon: ImageBitmap)

enum class DiagStatus(val label: String) {
    PASSED("PASSED"), AVAILABLE("AVAILABLE"), WARNING("WARNING"), UNAVAILABLE("UNAVAILABLE")
}

data class DiagItem(val title: String, val status: DiagStatus, val detail: String)

enum class AccentChoice(val label: String) { CRIMSON("Crimson"), SCARLET("Scarlet"), DEEP("Deep red") }

data class AppSettings(
    val refreshMs: Long = 2000L,
    val darkTheme: Boolean = true,
    val accent: AccentChoice = AccentChoice.CRIMSON,
    val binaryUnits: Boolean = true,
)
