package com.collingstudio.control.feature.diagnostics

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.collingstudio.control.core.ui.components.*
import com.collingstudio.control.core.ui.theme.*
import com.collingstudio.control.domain.model.DiagItem
import com.collingstudio.control.domain.model.DiagStatus

@Composable
private fun statusColor(s: DiagStatus): Color = when (s) {
    DiagStatus.PASSED -> Success
    DiagStatus.AVAILABLE -> col.text
    DiagStatus.WARNING -> Warning
    DiagStatus.UNAVAILABLE -> col.textSecondary
}

@Composable
fun DiagnosticsScreen(onBack: () -> Unit, vm: DiagnosticsViewModel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current

    ScreenColumn {
        ScreenHeader("Device Diagnostics", "Real checks only. Nothing is simulated.", onBack)

        ColButton(
            text = if (s.running) "RUNNING…" else if (s.hasRun) "RUN AGAIN" else "START DIAGNOSTICS",
            onClick = { vm.start() },
            enabled = !s.running,
            modifier = Modifier.fillMaxWidth(),
        )

        if (s.running && s.items.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = col.accent, strokeWidth = 3.dp)
            }
        }

        if (s.items.isNotEmpty()) {
            val counts = DiagStatus.values().associateWith { st -> s.items.count { it.status == st } }
            ColCard(Modifier.fillMaxWidth(), elevated = true) {
                Label("Summary")
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    DiagStatus.values().forEach { st ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${counts[st]}", color = statusColor(st), style = ColType.title)
                            Label(st.label.lowercase().replaceFirstChar { it.uppercase() })
                        }
                    }
                }
            }
            s.items.forEach { item -> DiagRow(item) }
        }

        if (s.hasRun) {
            ColButton("EXPORT TEXT REPORT", onClick = {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Colling Control diagnostic report")
                    putExtra(Intent.EXTRA_TEXT, vm.reportText())
                }
                ctx.startActivity(Intent.createChooser(send, "Export report"))
            }, modifier = Modifier.fillMaxWidth(), filled = false)
            NoteCard("Only the information shown above is included. The report is shared through the system share sheet and never uploaded by this app.")
        }
    }
}

@Composable
private fun DiagRow(item: DiagItem) {
    AnimatedVisibility(
        visibleState = remember { MutableTransitionState(false).apply { targetState = true } },
        enter = fadeIn() + slideInVertically { it / 4 },
    ) {
        ColCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.title, color = col.text, style = ColType.bodyStrong, modifier = Modifier.weight(1f))
                StatusPill(item.status.label, statusColor(item.status))
            }
            Spacer(Modifier.height(6.dp))
            Text(item.detail, color = col.textSecondary, style = ColType.small)
        }
    }
}
