package com.collingstudio.control.core.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.collingstudio.control.domain.model.AccentChoice
import com.collingstudio.control.domain.model.AppSettings

@Immutable
data class ColPalette(
    val background: Color,
    val background2: Color,
    val card: Color,
    val elevated: Color,
    val border: Color,
    val text: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentDark: Color,
    val isDark: Boolean,
)

val Success = Color(0xFF4CAF50)
val Warning = Color(0xFFFFB300)

fun accentColor(a: AccentChoice): Color = when (a) {
    AccentChoice.CRIMSON -> Color(0xFFE53935)
    AccentChoice.SCARLET -> Color(0xFFFF5252)
    AccentChoice.DEEP -> Color(0xFFC62828)
}

private fun accentDark(a: AccentChoice): Color = when (a) {
    AccentChoice.CRIMSON -> Color(0xFFB71C1C)
    AccentChoice.SCARLET -> Color(0xFFD32F2F)
    AccentChoice.DEEP -> Color(0xFF7F0000)
}

fun paletteFor(dark: Boolean, accent: AccentChoice): ColPalette =
    if (dark) ColPalette(
        background = Color(0xFF101010), background2 = Color(0xFF151515),
        card = Color(0xFF1C1C1C), elevated = Color(0xFF242424), border = Color(0xFF303030),
        text = Color.White, textSecondary = Color(0xFFA0A0A0),
        accent = accentColor(accent), accentDark = accentDark(accent), isDark = true,
    ) else ColPalette(
        background = Color(0xFFF4F4F4), background2 = Color(0xFFECECEC),
        card = Color.White, elevated = Color(0xFFF0F0F0), border = Color(0xFFDADADA),
        text = Color(0xFF141414), textSecondary = Color(0xFF626262),
        accent = accentColor(accent), accentDark = accentDark(accent), isDark = false,
    )

val LocalCol = staticCompositionLocalOf { paletteFor(true, AccentChoice.CRIMSON) }
val LocalBinaryUnits = staticCompositionLocalOf { true }

/** Current Colling palette. */
val col: ColPalette
    @Composable @ReadOnlyComposable get() = LocalCol.current

object ColType {
    private val sans = FontFamily.SansSerif
    val display = TextStyle(fontFamily = sans, fontSize = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
    val title = TextStyle(fontFamily = sans, fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp)
    val section = TextStyle(fontFamily = sans, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    val body = TextStyle(fontFamily = sans, fontSize = 14.sp, fontWeight = FontWeight.Normal)
    val bodyStrong = TextStyle(fontFamily = sans, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    val small = TextStyle(fontFamily = sans, fontSize = 12.sp, fontWeight = FontWeight.Normal)
    val label = TextStyle(fontFamily = sans, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp)
    val unit = TextStyle(fontFamily = sans, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    val nav = TextStyle(fontFamily = sans, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    val button = TextStyle(fontFamily = sans, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
    val mono = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp)
}

@Composable
fun ColTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val p = paletteFor(settings.darkTheme, settings.accent)
    val scheme = if (p.isDark) darkColorScheme(
        primary = p.accent, onPrimary = Color.White, background = p.background, onBackground = p.text,
        surface = p.card, onSurface = p.text, outline = p.border,
    ) else lightColorScheme(
        primary = p.accent, onPrimary = Color.White, background = p.background, onBackground = p.text,
        surface = p.card, onSurface = p.text, outline = p.border,
    )
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val c = WindowCompat.getInsetsController(window, view)
            c.isAppearanceLightStatusBars = !p.isDark
            c.isAppearanceLightNavigationBars = !p.isDark
        }
    }
    CompositionLocalProvider(LocalCol provides p, LocalBinaryUnits provides settings.binaryUnits) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
