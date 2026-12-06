package com.collingstudio.control.feature.apps

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.collingstudio.control.core.ui.components.*
import com.collingstudio.control.core.ui.theme.*
import com.collingstudio.control.domain.model.AppEntry

@Composable
fun AppsScreen(onBack: () -> Unit, vm: AppsViewModel = viewModel()) {
    val apps by vm.apps.collectAsStateWithLifecycle()
    val total by vm.total.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val ctx = LocalContext.current

    Column(Modifier.fillMaxSize().background(col.background).padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(16.dp))
        ScreenHeader("App Manager", "$total launchable apps visible to Colling Control", onBack)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { vm.query.value = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text("Search apps or package names", color = col.textSecondary, style = ColType.body) },
            leadingIcon = { GlyphIcon(Glyph.SEARCH, tint = col.textSecondary, iconSize = 20.dp) },
            textStyle = ColType.body,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = col.accent, unfocusedBorderColor = col.border,
                focusedContainerColor = col.card, unfocusedContainerColor = col.card,
                cursorColor = col.accent, focusedTextColor = col.text, unfocusedTextColor = col.text,
            ),
        )
        Spacer(Modifier.height(12.dp))
        if (loading) {
            Box(Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.TopCenter) {
                CircularProgressIndicator(color = col.accent, strokeWidth = 3.dp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(apps, key = { it.packageName }) { AppRow(it, ctx) }
                item {
                    NoteCard("Android's package-visibility rules limit this list to apps with a launcher icon. Apps can't be uninstalled from here.")
                }
            }
        }
    }
}

@Composable
private fun AppRow(app: AppEntry, ctx: Context) {
    ColCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(app.icon, contentDescription = app.label, modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(app.label, color = col.text, style = ColType.bodyStrong, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(app.packageName, color = col.textSecondary, style = ColType.mono, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ColButton("OPEN", onClick = { openApp(ctx, app.packageName) }, modifier = Modifier.weight(1f), height = 38.dp)
            ColButton("SETTINGS", onClick = { openAppSettings(ctx, app.packageName) }, modifier = Modifier.weight(1f), filled = false, height = 38.dp)
        }
    }
}

private fun openApp(ctx: Context, pkg: String) {
    val intent = ctx.packageManager.getLaunchIntentForPackage(pkg)
    if (intent == null) {
        Toast.makeText(ctx, "This app can't be opened.", Toast.LENGTH_SHORT).show()
        return
    }
    try { ctx.startActivity(intent) } catch (_: ActivityNotFoundException) {
        Toast.makeText(ctx, "This app can't be opened.", Toast.LENGTH_SHORT).show()
    }
}

private fun openAppSettings(ctx: Context, pkg: String) {
    val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg"))
    try { ctx.startActivity(i) } catch (_: ActivityNotFoundException) {
        Toast.makeText(ctx, "Settings page unavailable.", Toast.LENGTH_SHORT).show()
    }
}
