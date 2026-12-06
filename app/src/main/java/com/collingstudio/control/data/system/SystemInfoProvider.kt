package com.collingstudio.control.data.system

import android.os.Build
import com.collingstudio.control.domain.model.DeviceInfo

class SystemInfoProvider {
    fun device(): DeviceInfo {
        val soc = if (Build.VERSION.SDK_INT >= 31) {
            listOf(Build.SOC_MANUFACTURER, Build.SOC_MODEL)
                .filter { it.isNotBlank() && it != Build.UNKNOWN }
                .joinToString(" ")
                .ifBlank { null }
        } else null
        return DeviceInfo(
            manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() },
            model = Build.MODEL.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            androidVersion = Build.VERSION.RELEASE.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            hardware = Build.HARDWARE.orEmpty(),
            primaryAbi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty(),
            cores = Runtime.getRuntime().availableProcessors(),
            soc = soc,
        )
    }
}
