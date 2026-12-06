package com.collingstudio.control.data.system

import android.os.Process
import android.os.SystemClock

/**
 * Measures CPU time consumed by THIS app's process only.
 * Android 8+ blocks apps from reading device-wide CPU usage (/proc/stat), so that is never faked.
 */
class ProcessCpuSampler {
    private val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
    private var lastCpu = Process.getElapsedCpuTime()
    private var lastWall = SystemClock.elapsedRealtime()

    @Synchronized
    fun reset() {
        lastCpu = Process.getElapsedCpuTime()
        lastWall = SystemClock.elapsedRealtime()
    }

    @Synchronized
    fun sample(): Float? {
        val cpu = Process.getElapsedCpuTime()
        val wall = SystemClock.elapsedRealtime()
        val dWall = wall - lastWall
        if (dWall < 300) return null
        val dCpu = cpu - lastCpu
        lastCpu = cpu
        lastWall = wall
        return (dCpu.toFloat() / (dWall * cores) * 100f).coerceIn(0f, 100f)
    }
}
