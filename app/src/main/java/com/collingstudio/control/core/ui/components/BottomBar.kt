package com.collingstudio.control.core.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.collingstudio.control.core.ui.theme.ColType
import com.collingstudio.control.core.ui.theme.col

class BottomItem(val route: String, val label: String, val glyph: Glyph)

@Composable
fun ColBottomBar(items: List<BottomItem>, current: String?, onSelect: (String) -> Unit) {
    Column(Modifier.background(col.background2)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(col.border))
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 8.dp, vertical = 6.dp)) {
            items.forEach { item ->
                val selected = item.route == current
                val tint by animateColorAsState(if (selected) col.accent else col.textSecondary, tween(200), label = "navTint")
                val barW by animateDpAsState(if (selected) 22.dp else 0.dp, tween(220), label = "navBar")
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { onSelect(item.route) }.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.width(barW).height(3.dp).clip(RoundedCornerShape(50)).background(col.accent))
                    Spacer(Modifier.height(6.dp))
                    GlyphIcon(item.glyph, tint = tint)
                    Spacer(Modifier.height(4.dp))
                    Text(item.label, color = tint, style = ColType.nav)
                }
            }
        }
    }
}
