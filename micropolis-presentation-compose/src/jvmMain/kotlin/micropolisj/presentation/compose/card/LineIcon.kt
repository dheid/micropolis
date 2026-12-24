package micropolisj.presentation.compose.card

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser

// the icons are drawn in lines on a square of this edge
private const val GRID = 16f
private const val LINE = 1.4f

/** A warning triangle, for what is wrong. */
internal const val WARNING_ICON: String = "M8 2.2L14.2 13H1.8zM8 6.5v3M8 11.2v0.1"

/** A check mark in a circle, for what is good. */
internal const val CHECK_ICON: String = "M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0M5.2 8.2l2 2l3.6-4"

/** Draws the [outline] of an icon in lines of [color], as large as [modifier] makes it. */
@Composable
internal fun LineIcon(outline: String, color: Color, modifier: Modifier) {
  val path = remember(outline) { PathParser().parsePathString(outline).toPath() }
  Canvas(modifier) {
    scale(size.minDimension / GRID, Offset.Zero) {
      drawPath(
        path,
        color,
        style = Stroke(LINE, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    }
  }
}
