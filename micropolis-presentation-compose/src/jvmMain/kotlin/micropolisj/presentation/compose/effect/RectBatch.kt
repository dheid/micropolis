package micropolisj.presentation.compose.effect

import org.jetbrains.skia.BlendMode
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Paint
import org.jetbrains.skia.VertexMode

/** Two triangles. */
private const val CORNERS = 6

/** An x and a y for each corner. */
private const val COORDINATES = 2 * CORNERS
private const val FIRST_CAPACITY = 64

/**
 * Rectangles of one color each, collected to be drawn with a single call. Its arrays are kept from
 * one picture to the next and grow when needed. Skia draws them whole, so the unused rest holds
 * triangles without an area, which paint nothing.
 */
internal class RectBatch {
  private var positions = FloatArray(FIRST_CAPACITY * COORDINATES)
  private var colors = IntArray(FIRST_CAPACITY * CORNERS)
  private val paint = Paint().apply { isAntiAlias = false }
  private var count = 0

  /** How many rectangles at the start of the arrays may have an area. */
  private var used = 0

  /** Forgets the rectangles of the last picture. */
  fun clear() {
    count = 0
  }

  /** Adds the rectangle from [left] and [top] to [right] and [bottom] in the color [argb]. */
  fun add(left: Float, top: Float, right: Float, bottom: Float, argb: Int) {
    if (count * CORNERS == colors.size) {
      positions = positions.copyOf(positions.size * 2)
      colors = colors.copyOf(colors.size * 2)
    }
    var next = count * COORDINATES
    fun corner(x: Float, y: Float) {
      positions[next++] = x
      positions[next++] = y
    }
    corner(left, top)
    corner(right, top)
    corner(right, bottom)
    corner(left, top)
    corner(right, bottom)
    corner(left, bottom)
    colors.fill(argb, count * CORNERS, (count + 1) * CORNERS)
    count++
  }

  /** Draws the rectangles in the order they were added, without anti-aliasing. */
  fun draw(canvas: Canvas) {
    if (used > count) positions.fill(0f, count * COORDINATES, used * COORDINATES)
    used = count
    if (count == 0) return
    // without a shader the colors of the corners are what is painted
    canvas.drawVertices(
      VertexMode.TRIANGLES,
      positions,
      colors,
      null,
      null,
      BlendMode.DST,
      paint,
    )
  }
}
