package com.collingstudio.control.core.util

import androidx.compose.runtime.Composable
import com.collingstudio.control.core.ui.theme.LocalBinaryUnits
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Locale
import kotlin.math.roundToInt

/** Returns number + unit, e.g. ("7.4", "GiB"). */
fun splitBytes(bytes: Long, binary: Boolean): Pair<String, String> {
    val base = if (binary) 1024.0 else 1000.0
    val units = if (binary) listOf("B", "KiB", "MiB", "GiB", "TiB") else listOf("B", "KB", "MB", "GB", "TB")
    var v = bytes.toDouble()
    var i = 0
    while (v >= base && i < units.lastIndex) { v /= base; i++ }
    val num = if (i == 0) bytes.toString() else String.format(Locale.US, "%.1f", v)
    return num to units[i]
}

fun formatBytes(bytes: Long, binary: Boolean): String = splitBytes(bytes, binary).let { "${it.first} ${it.second}" }

@Composable
fun bytesText(bytes: Long): String = formatBytes(bytes, LocalBinaryUnits.current)

fun percentText(fraction: Float): String = "${(fraction * 100).roundToInt()}%"

fun ticker(ms: Long): Flow<Unit> = flow {
    while (true) {
        emit(Unit)
        delay(ms)
    }
}
