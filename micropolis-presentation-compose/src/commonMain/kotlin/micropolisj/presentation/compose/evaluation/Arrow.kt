package micropolisj.presentation.compose.evaluation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope

private const val ARROW_STROKES = 6f

/** An arrow that fills the drawing area, pointing [up] or down. */
internal fun DrawScope.drawArrow(color: Color, up: Boolean) {
  val tip = if (up) 0f else size.height
  val tail = size.height - tip
  val middle = size.width / 2
  val head = if (up) size.height / 2 else -size.height / 2
  val stroke = size.width / ARROW_STROKES
  drawLine(color, Offset(middle, tail), Offset(middle, tip), stroke, StrokeCap.Round)
  drawLine(color, Offset(0f, tip + head), Offset(middle, tip), stroke, StrokeCap.Round)
  drawLine(color, Offset(size.width, tip + head), Offset(middle, tip), stroke, StrokeCap.Round)
}
