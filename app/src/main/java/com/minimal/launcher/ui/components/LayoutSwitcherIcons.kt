package com.minimal.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.ui.theme.AccentWhite

/**
 * Renders distinct layout switcher icons for each drawer layout mode:
 * - Category: standard folder silhouette
 * - Tabs: folder icon overlaid with horizontal left-and-right arrows (← →)
 * - Horizontal: clean stylized 'H'
 * - Vertical: clean stylized 'V'
 */
@Composable
fun LayoutModeIcon(
    style: AppDrawerStyle,
    tint: Color = AccentWhite,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = (minOf(w, h) * 0.11f).coerceAtLeast(1.8f)

        when (style) {
            AppDrawerStyle.FOLDERS -> {
                val folderPath = Path().apply {
                    moveTo(w * 0.12f, h * 0.24f)
                    lineTo(w * 0.40f, h * 0.24f)
                    lineTo(w * 0.50f, h * 0.34f)
                    lineTo(w * 0.88f, h * 0.34f)
                    lineTo(w * 0.88f, h * 0.80f)
                    lineTo(w * 0.12f, h * 0.80f)
                    close()
                }
                drawPath(
                    path = folderPath,
                    color = tint,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            AppDrawerStyle.TAB -> {
                val folderPath = Path().apply {
                    moveTo(w * 0.10f, h * 0.22f)
                    lineTo(w * 0.38f, h * 0.22f)
                    lineTo(w * 0.48f, h * 0.32f)
                    lineTo(w * 0.90f, h * 0.32f)
                    lineTo(w * 0.90f, h * 0.80f)
                    lineTo(w * 0.10f, h * 0.80f)
                    close()
                }
                drawPath(
                    path = folderPath,
                    color = tint,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                // Horizontal left-and-right arrows inside the folder indicating tab switching
                val arrowY = h * 0.56f
                val arrowL = w * 0.24f
                val arrowR = w * 0.76f
                val head = minOf(w, h) * 0.13f
                val arrowStroke = strokeWidth * 0.95f
                drawLine(tint, Offset(arrowL, arrowY), Offset(arrowR, arrowY), strokeWidth = arrowStroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(arrowL + head, arrowY - head * 0.85f), Offset(arrowL, arrowY), strokeWidth = arrowStroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(arrowL + head, arrowY + head * 0.85f), Offset(arrowL, arrowY), strokeWidth = arrowStroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(arrowR - head, arrowY - head * 0.85f), Offset(arrowR, arrowY), strokeWidth = arrowStroke, cap = StrokeCap.Round)
                drawLine(tint, Offset(arrowR - head, arrowY + head * 0.85f), Offset(arrowR, arrowY), strokeWidth = arrowStroke, cap = StrokeCap.Round)
            }

            AppDrawerStyle.HORIZONTAL_GRID -> {
                // Stylized 'H' for Horizontal Grid
                val xL = w * 0.26f
                val xR = w * 0.74f
                val yT = h * 0.20f
                val yB = h * 0.80f
                val yM = h * 0.50f
                val sw = strokeWidth * 1.15f
                drawLine(tint, Offset(xL, yT), Offset(xL, yB), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(xR, yT), Offset(xR, yB), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(xL, yM), Offset(xR, yM), strokeWidth = sw, cap = StrokeCap.Round)
                drawRoundRect(
                    color = tint.copy(alpha = 0.35f),
                    topLeft = Offset(w * 0.10f, h * 0.10f),
                    size = Size(w * 0.80f, h * 0.80f),
                    cornerRadius = CornerRadius(w * 0.20f, h * 0.20f),
                    style = Stroke(width = strokeWidth * 0.65f)
                )
            }

            AppDrawerStyle.VERTICAL_GRID -> {
                // Stylized 'V' for Vertical Grid
                val xL = w * 0.26f
                val xR = w * 0.74f
                val xM = w * 0.50f
                val yT = h * 0.22f
                val yB = h * 0.78f
                val sw = strokeWidth * 1.15f
                drawLine(tint, Offset(xL, yT), Offset(xM, yB), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(xR, yT), Offset(xM, yB), strokeWidth = sw, cap = StrokeCap.Round)
                drawRoundRect(
                    color = tint.copy(alpha = 0.35f),
                    topLeft = Offset(w * 0.10f, h * 0.10f),
                    size = Size(w * 0.80f, h * 0.80f),
                    cornerRadius = CornerRadius(w * 0.20f, h * 0.20f),
                    style = Stroke(width = strokeWidth * 0.65f)
                )
            }

            AppDrawerStyle.MINIMAL -> {
                // Clean A–Z horizontal text-row lines for Minimal Drawer
                val sw = strokeWidth * 1.05f
                drawLine(tint, Offset(w * 0.22f, h * 0.30f), Offset(w * 0.78f, h * 0.30f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.64f, h * 0.50f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.22f, h * 0.70f), Offset(w * 0.72f, h * 0.70f), strokeWidth = sw, cap = StrokeCap.Round)
                drawRoundRect(
                    color = tint.copy(alpha = 0.35f),
                    topLeft = Offset(w * 0.10f, h * 0.10f),
                    size = Size(w * 0.80f, h * 0.80f),
                    cornerRadius = CornerRadius(w * 0.20f, h * 0.20f),
                    style = Stroke(width = strokeWidth * 0.65f)
                )
            }
        }
    }
}
