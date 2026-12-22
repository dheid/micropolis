package micropolisj.presentation.compose.status

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ICON_SIZE = 16.dp

// the pictures are drawn on a grid of 24 x 24
private const val GRID = 24f
private const val MIDDLE = GRID / 2f
private const val LINE = 2.25f
private const val CLOCK_RADIUS = 9f
private val HOUR_HAND_END = Offset(MIDDLE, 7f)
private val MINUTE_HAND_END = Offset(15.5f, 14f)
private const val SUN_RADIUS = 4f
private const val RAY_START = 8f
private const val RAY_END = 10f
private const val RAYS = 8
private const val CRESCENT = "M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z"

/** The segmented control for the light of the map. */
@Composable
internal fun Lights(light: LightChoices) {
  BarTrack(light.label) {
    light.choices.forEach { choice ->
      BarSegment(choice.name, choice.selected, choice.onChoose, light.unavailable) { color ->
        Canvas(Modifier.size(ICON_SIZE)) {
          scale(size.width / GRID, Offset.Zero) { drawLight(choice.icon, color) }
        }
      }
    }
  }
}

private fun DrawScope.drawLight(icon: LightIcon, color: Color) {
  val line = Stroke(LINE, cap = StrokeCap.Round)
  val middle = Offset(MIDDLE, MIDDLE)
  when (icon) {
    LightIcon.CLOCK -> {
      drawCircle(color, CLOCK_RADIUS, middle, style = line)
      drawLine(color, HOUR_HAND_END, middle, LINE, StrokeCap.Round)
      drawLine(color, middle, MINUTE_HAND_END, LINE, StrokeCap.Round)
    }
    LightIcon.SUN -> {
      drawCircle(color, SUN_RADIUS, middle, style = line)
      repeat(RAYS) { ray ->
        val angle = 2 * PI.toFloat() * ray / RAYS
        val direction = Offset(cos(angle), sin(angle))
        drawLine(
          color,
          middle + direction * RAY_START,
          middle + direction * RAY_END,
          LINE,
          StrokeCap.Round,
        )
      }
    }
    LightIcon.MOON -> drawPath(PathParser().parsePathString(CRESCENT).toPath(), color, style = line)
  }
}
