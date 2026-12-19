package micropolisj.presentation.compose.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.graph.GraphData

private val WIDTH = 28.dp
private val HEIGHT = 3.dp

/** How much of the first dash of a long pattern the short swatch shows, in dp. */
private const val FIRST_DASH_SHOWN = 4f

/**
 * A piece of the line of one curve, dashed as [dashOf] dashes the curve, so that button and curve
 * are matched also without color. A long first dash is cut short, or the swatch would look solid.
 */
@Composable
internal fun CurveSwatch(data: GraphData, color: Color) {
  Canvas(Modifier.size(WIDTH, HEIGHT)) {
    val dash = dashOf(data)
    val effect = dash?.let { lengths ->
      val phase = (lengths.first() - FIRST_DASH_SHOWN).coerceAtLeast(0f)
      PathEffect.dashPathEffect(
        lengths.map { it.dp.toPx() }.toFloatArray(),
        phase.dp.toPx(),
      )
    }
    drawLine(
      color,
      Offset(0f, size.height / 2),
      Offset(size.width, size.height / 2),
      strokeWidth = size.height,
      pathEffect = effect,
    )
  }
}
