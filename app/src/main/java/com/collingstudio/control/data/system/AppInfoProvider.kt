package com.collingstudio.control.data.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.collingstudio.control.domain.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Lists launchable apps only – respects Android package-visibility rules. */
class AppInfoProvider(private val context: Context) {

    private fun queryLaunchable(): List<ResolveInfo> = runCatching {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val pm = context.packageManager
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
    }.getOrDefault(emptyList())

    suspend fun launchableApps(): List<AppEntry> = withContext(Dispatchers.Default) {
        val pm = context.packageManager
        queryLaunchable()
            .distinctBy { it.activityInfo.packageName }
            .mapNotNull { ri ->
                runCatching {
                    AppEntry(
                        label = ri.loadLabel(pm).toString(),
                        packageName = ri.activityInfo.packageName,
                        icon = ri.loadIcon(pm).toBitmap(96, 96).asImageBitmap(),
                    )
                }.getOrNull()
            }
            .sortedBy { it.label.lowercase() }
    }

    /** Sum of base APK file sizes of launchable apps (split APKs and app data are not included). */
    suspend fun apkBytes(): Long? = withContext(Dispatchers.IO) {
        runCatching {
            queryLaunchable()
                .distinctBy { it.activityInfo.packageName }
                .sumOf { File(it.activityInfo.applicationInfo.sourceDir).length() }
        }.getOrNull()
    }
}
