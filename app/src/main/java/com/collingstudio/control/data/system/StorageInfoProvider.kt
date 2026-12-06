package com.collingstudio.control.data.system

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import com.collingstudio.control.domain.model.StorageCategory
import com.collingstudio.control.domain.model.StorageInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StorageInfoProvider(private val context: Context) {

    fun totals(): StorageInfo? = runCatching {
        val st = StatFs(Environment.getDataDirectory().path)
        StorageInfo(st.totalBytes, st.availableBytes)
    }.getOrNull()

    fun hasMediaPermission(): Boolean = requiredPermissions().all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun categories(info: StorageInfo?, appBytes: Long?): List<StorageCategory> =
        withContext(Dispatchers.IO) {
            val granted = hasMediaPermission()
            val need = "Media access not granted"
            val images = if (granted) sumSize(MediaStore.Images.Media.EXTERNAL_CONTENT_URI) else null
            val videos = if (granted) sumSize(MediaStore.Video.Media.EXTERNAL_CONTENT_URI) else null
            val audio = if (granted) sumSize(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI) else null
            val downloads = if (granted) sumSize(MediaStore.Downloads.EXTERNAL_CONTENT_URI) else null
            val known = listOf(images, videos, audio, downloads, appBytes)
            val other = if (info != null && known.all { it != null }) {
                (info.usedBytes - known.sumOf { it ?: 0L }).coerceAtLeast(0)
            } else null
            listOf(
                StorageCategory("Applications", appBytes, if (appBytes == null) "Unavailable" else "APK files of launchable apps"),
                StorageCategory("Images", images, if (images == null) need else null),
                StorageCategory("Videos", videos, if (videos == null) need else null),
                StorageCategory("Audio", audio, if (audio == null) need else null),
                StorageCategory("Downloads", downloads, if (downloads == null) need else "Files visible to this app"),
                StorageCategory("Other files", other, if (other == null) "Needs the values above" else "Calculated: app data, system, rest"),
            )
        }

    private fun sumSize(uri: Uri): Long? = runCatching {
        var total = 0L
        val cursor = context.contentResolver.query(uri, arrayOf(MediaStore.MediaColumns.SIZE), null, null, null)
            ?: return@runCatching null
        cursor.use { c ->
            val idx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            while (c.moveToNext()) total += c.getLong(idx)
        }
        total
    }.getOrNull()

    companion object {
        fun requiredPermissions(): List<String> =
            if (Build.VERSION.SDK_INT >= 33) listOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO,
            ) else listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
}
