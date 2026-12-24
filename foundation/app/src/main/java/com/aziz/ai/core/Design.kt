package com.aziz.ai.core

import androidx.compose.material3.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import com.aziz.ai.R

val Cyan = Color(0xFF00D9FF)
val Violet = Color(0xFF8B5CF6)
val Night = darkColorScheme(
    background = Color(0xFF080B12), surface = Color(0xFF111827),
    primary = Cyan, secondary = Violet, onPrimary = Color(0xFF080B12),
    onBackground = Color(0xFFF8FAFC), onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF94A3B8)
)
val Day = lightColorScheme(
    background = Color(0xFFF1F5FA), surface = Color.White,
    primary = Color(0xFF006D86), secondary = Color(0xFF7041CF),
    onSurfaceVariant = Color(0xFF475569)
)

@Composable
fun Glyph(id: Int, modifier: Modifier, tint: Color = LocalContentColor.current) {
    val path = remember(id) {
        PathParser().parsePathString(when (id) {
            R.string.home -> "M3 10L12 3L21 10V20H15V14H9V20H3Z"
            R.string.chat -> "M3 17V7Q3 4 6 4H18Q21 4 21 7V15Q21 18 18 18H9L3 22Z M8 10H16 M8 14H12"
            R.string.tasks -> "M8 5H4V21H20V5H16 M8 3H16V7H8Z M8 14L11 17L16 11"
            R.string.permissions -> "M12 2L21 6Q21 18 12 22Q3 18 3 6Z M8 12L11 15L16 9"
            R.string.settings -> "M9 3L10 1.8H14L15 4L18 5L20 5L22 9L20 12L22 15L20 19L17 19L15 20L14 22H10L9 20L6 19H4L2 15L4 12L2 9L4 5H7Z M8 12A4 4 0 1 0 16 12A4 4 0 1 0 8 12"
            R.string.overlay_label -> "M3 4H16V9H3Z M8 11H21V21H8Z M11 14H18"
            R.string.notify_label -> "M4 18H20L18 14V10Q18 4 12 4Q6 4 6 10V14Z M10 21H14 M12 4V2"
            R.string.capture_label -> "M3 9V4H8 M16 4H21V9 M3 15V20H8 M16 20H21V15 M8 12A4 4 0 1 0 16 12A4 4 0 1 0 8 12"
            R.string.mic -> "M9 5A3 3 0 0 1 15 5V11A3 3 0 0 1 9 11Z M5 10V11A7 7 0 0 0 19 11V10 M12 18V22 M9 22H15"
            else -> "M3 3L22 12L3 21L6 12Z M6 12H21"
        }).toPath()
    }
    Canvas(modifier) {
        scale(size.minDimension / 24f, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            drawPath(path, tint, style = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
