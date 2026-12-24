package micropolisj.presentation.compose.minimap

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

// half the length and half the width of an arm of the cross, and the width of its dark outline
private val ARM = 3.dp
private val THICK = 1.dp
private val OUTLINE = 1.dp

/** How far the cross with its outline reaches from its middle. */
internal val WEAK_POINT_REACH = ARM + OUTLINE

/**
 * A white cross in a dark outline around [middle], which stands out on every shade of the map and
 * by its shape as well. A cross near a border is moved so that it stays inside the drawn area.
 */
internal fun DrawScope.weakPointCross(middle: Offset) {
  val reach = WEAK_POINT_REACH.toPx()
  val center =
    Offset(
      middle.x.roundToInt().toFloat().coerceIn(reach, maxOf(reach, size.width - reach)),
      middle.y.roundToInt().toFloat().coerceIn(reach, maxOf(reach, size.height - reach)),
    )
  cross(Color.Black, center, ARM.toPx() + OUTLINE.toPx(), THICK.toPx() + OUTLINE.toPx())
  cross(Color.White, center, ARM.toPx(), THICK.toPx())
}

private fun DrawScope.cross(color: Color, center: Offset, arm: Float, thick: Float) {
  drawRect(color, center - Offset(arm, thick), Size(arm * 2, thick * 2))
  drawRect(color, center - Offset(thick, arm), Size(thick * 2, arm * 2))
}
