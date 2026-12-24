package micropolisj.presentation.compose.query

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
import micropolisj.presentation.client.query.ZoneMeasure

// the icons are drawn in lines on a square of this edge
private const val GRID = 16f
private const val LINE = 1.4f

/** A warning triangle, for what is wrong at a place. */
internal const val WARNING_ICON: String = "M8 2.2L14.2 13H1.8zM8 6.5v3M8 11.2v0.1"

/** A check mark in a circle, for what is good about a place. */
internal const val CHECK_ICON: String = "M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0M5.2 8.2l2 2l3.6-4"

/** The outline of the icon of a measure: houses, a coin, a shield, a cloud and so on. */
internal fun iconOf(measure: ZoneMeasure): String =
  when (measure) {
    ZoneMeasure.DENSITY -> "M3 13V6h4v7M7 13V3h6v10M9.5 6h1M9.5 9h1"
    ZoneMeasure.VALUE ->
      "M13.5 8a5.5 5.5 0 1 1-11 0a5.5 5.5 0 1 1 11 0M8 5v6" +
        "M9.8 6.2C9 5.4 6.4 5.4 6.4 6.8c0 1.6 3.3 0.8 3.3 2.4c0 1.4-2.7 1.4-3.5 0.6"
    ZoneMeasure.CRIME -> "M8 2.2L13 4v4c0 3-2.2 5-5 6c-2.8-1-5-3-5-6V4z"
    ZoneMeasure.POLLUTION ->
      "M4.5 12.5h7a2.6 2.6 0 0 0 0.3-5.2A3.8 3.8 0 0 0 4.6 6.6a3 3 0 0 0-0.1 5.9z"
    ZoneMeasure.GROWTH -> "M2.5 12L6.5 8l2.5 2.5l4.5-5M10 5.5h3.5V9"
    ZoneMeasure.VISITS ->
      "M8 7.5a2.5 2.5 0 1 1 0-5a2.5 2.5 0 1 1 0 5M3 13.5c0-2.8 2.2-4.5 5-4.5s5 1.7 5 4.5"
    ZoneMeasure.TRAFFIC -> "M2.5 11V8.5L4 5h8l1.5 3.5V11zM4.5 11v1.5M11.5 11v1.5M2.5 8.5h11"
  }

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
