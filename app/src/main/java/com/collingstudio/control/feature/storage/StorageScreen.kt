package com.collingstudio.control.feature.storage

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.collingstudio.control.core.ui.components.*
import com.collingstudio.control.core.ui.theme.*
import com.collingstudio.control.core.util.bytesText
import com.collingstudio.control.core.util.percentText
import com.collingstudio.control.data.system.StorageInfoProvider

private val categoryColors = listOf(
    Color(0xFFE53935), Color(0xFFFF6F60), Color(0xFFB71C1C),
    Color(0xFF9E9E9E), Color(0xFF616161), Color(0xFF3E3E3E),
)

@Composable
fun StorageScreen(vm: StorageViewModel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { vm.refresh() }
    LaunchedEffect(Unit) { vm.refresh() }

    ScreenColumn {
        Column {
            Text("Storage Analyzer", color = col.text, style = ColType.title)
            Body("Internal storage usage.")
        }

        val info = s.info
        ColCard(Modifier.fillMaxWidth()) {
            Label("Internal storage")
            Spacer(Modifier.height(10.dp))
            if (info == null) {
                if (s.loading) CircularProgressIndicator(color = col.accent, strokeWidth = 3.dp) else UnavailableText("Storage information is unavailable.")
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    BigNumber(percentText(info.usedFraction), color = col.accent, size = 40.sp)
                    Body("used of ${bytesText(info.totalBytes)}")
                }
                Spacer(Modifier.height(14.dp))
                UsageBar(info.usedFraction, height = 16.dp)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Label("Used"); Text(bytesText(info.usedBytes), color = col.text, style = ColType.section) }
                    Column { Label("Free"); Text(bytesText(info.freeBytes), color = col.text, style = ColType.section) }
                    Column { Label("Total"); Text(bytesText(info.totalBytes), color = col.text, style = ColType.section) }
                }
                Spacer(Modifier.height(12.dp))
                NoteCard("Reported by Android for the user-data partition; the system partition is not included.")
            }
        }

        ColCard(Modifier.fillMaxWidth()) {
            Label("Categories")
            Spacer(Modifier.height(12.dp))
            if (info != null && s.categories.isNotEmpty() && info.usedBytes > 0) {
                SegmentedBar(
                    s.categories.mapIndexed { i, c ->
                        BarSegment(((c.bytes ?: 0L).toFloat() / info.usedBytes), categoryColors[i % categoryColors.size])
                    }
                )
                Spacer(Modifier.height(14.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                s.categories.forEachIndexed { i, c ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(categoryColors[i % categoryColors.size]))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.name, color = col.text, style = ColType.bodyStrong)
                            c.note?.let { Text(it, color = col.textSecondary, style = ColType.small) }
                        }
                        if (c.bytes == null) UnavailableText() else Text(bytesText(c.bytes), color = col.text, style = ColType.bodyStrong)
                    }
                }
            }
            if (!s.mediaGranted && !s.loading) {
                Spacer(Modifier.height(14.dp))
                NoteCard("To total your photos, videos, audio and downloads, Colling Control needs read access to media. It only adds up file sizes locally; nothing is uploaded.")
                Spacer(Modifier.height(10.dp))
                ColButton("GRANT MEDIA ACCESS", onClick = {
                    permLauncher.launch(StorageInfoProvider.requiredPermissions().toTypedArray())
                }, modifier = Modifier.fillMaxWidth(), filled = false)
            }
            Spacer(Modifier.height(10.dp))
            Body("Private data of other apps cannot be read by Android's design, so it is only counted in \"Other files\".")
        }

        ColButton("OPEN STORAGE SETTINGS", onClick = {
            val intents = listOf(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS), Intent(Settings.ACTION_SETTINGS))
            for (i in intents) {
                try { ctx.startActivity(i); break } catch (_: ActivityNotFoundException) { }
            }
        }, modifier = Modifier.fillMaxWidth())
    }
}
