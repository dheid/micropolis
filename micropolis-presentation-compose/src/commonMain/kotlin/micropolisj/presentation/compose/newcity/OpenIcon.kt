package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import micropolisj.presentation.compose.theme.MicropolisTheme

// the icons are drawn on a grid of 24 units, as the mockups give them
private const val GRID = 24f
private const val STROKE = 2f

/**
 * The line icons of the buttons that open a city, each a few lines through points of a grid of 24
 * units, given as pairs of coordinates.
 */
internal enum class OpenIcon(vararg lines: FloatArray) {
  /** A folder: load a city file. */
  FOLDER(floatArrayOf(3f, 7f, 9f, 7f, 11f, 9f, 21f, 9f, 21f, 19f, 3f, 19f, 3f, 7f)),

  /** Three buildings: the sample cities. */
  CITIES(
    floatArrayOf(4f, 20f, 4f, 10f, 9f, 10f, 9f, 20f, 4f, 20f),
    floatArrayOf(10f, 20f, 10f, 4f, 15f, 4f, 15f, 20f, 10f, 20f),
    floatArrayOf(16f, 20f, 16f, 13f, 20f, 13f, 20f, 20f, 16f, 20f),
  ),

  /** A flag on its pole: the scenarios. */
  FLAG(floatArrayOf(5f, 21f, 5f, 4f, 16f, 4f, 14f, 8f, 16f, 12f, 5f, 12f)),

  /** A sheet of a calendar: the map of the week. */
  CALENDAR(
    floatArrayOf(4f, 6f, 20f, 6f, 20f, 20f, 4f, 20f, 4f, 6f),
    floatArrayOf(4f, 11f, 20f, 11f),
    floatArrayOf(8f, 3f, 8f, 8f),
    floatArrayOf(16f, 3f, 16f, 8f),
  ),

  /** A target: the challenge of a friend. */
  TARGET(
    floatArrayOf(12f, 4f, 20f, 12f, 12f, 20f, 4f, 12f, 12f, 4f),
    floatArrayOf(12f, 9f, 15f, 12f, 12f, 15f, 9f, 12f, 12f, 9f),
  );

  val lines: List<FloatArray> = lines.toList()
}

/** Draws [icon] in the accent color at the size of a small icon. */
@Composable
internal fun OpenIconImage(icon: OpenIcon) {
  val color = MaterialTheme.colorScheme.primary
  Canvas(Modifier.size(MicropolisTheme.sizes.smallIcon)) {
    val unit = size.minDimension / GRID
    val path = Path()
    icon.lines.forEach { points ->
      path.moveTo(points[0] * unit, points[1] * unit)
      for (index in 2 until points.size step 2) {
        path.lineTo(points[index] * unit, points[index + 1] * unit)
      }
    }
    drawPath(path, color, style = Stroke(STROKE * unit, join = StrokeJoin.Round))
  }
}
