package micropolisj.presentation.compose.minimap

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import micropolisj.foundation.view.SpriteKind
import micropolisj.presentation.client.minimap.MiniMapPulse
import micropolisj.presentation.client.minimap.MiniMapScene

private val DISASTER = Color(0xffe8261c)

// the outlines of the marks, in pixels of the small map around their middle; x and y take turns
private val TRAIN = floatArrayOf(-6f, -3f, 6f, -3f, 6f, 3f, -6f, 3f)
private val SHIP = floatArrayOf(-7f, -1f, -1f, -1f, -1f, -7f, 4f, -1f, 7f, -1f, 4f, 4f, -4f, 4f)
private val AIRPLANE =
  floatArrayOf(
    0f,
    -7f,
    2f,
    -2f,
    7f,
    1f,
    7f,
    3f,
    2f,
    2f,
    1f,
    5f,
    4f,
    7f,
    -4f,
    7f,
    -1f,
    5f,
    -2f,
    2f,
    -7f,
    3f,
    -7f,
    1f,
    -2f,
    -2f,
  )
private val MONSTER =
  floatArrayOf(
    -8f,
    -8f,
    -3f,
    -4f,
    0f,
    -9f,
    3f,
    -4f,
    8f,
    -8f,
    7f,
    1f,
    9f,
    8f,
    3f,
    5f,
    -3f,
    5f,
    -9f,
    8f,
    -7f,
    1f,
  )
private val TORNADO =
  floatArrayOf(
    -8f,
    -8f,
    8f,
    -8f,
    4f,
    -3f,
    6f,
    -3f,
    1f,
    3f,
    3f,
    3f,
    -1f,
    9f,
    -1f,
    3f,
    -4f,
    3f,
    -3f,
    -3f,
    -6f,
    -3f,
  )
private const val ROTOR = 7f
private const val CABIN = 3.5f

/**
 * Draws the mark of [kind] with its middle at [x], [y], [scale] times as large as on a small map at
 * 100 %. The shape tells the kinds apart; disasters are red as well.
 */
internal fun DrawScope.drawVehicle(kind: SpriteKind, x: Float, y: Float, scale: Float) {
  withTransform({
    translate(x, y)
    scale(scale, scale, Offset.Zero)
  }) {
    drawIntoCanvas { canvas ->
      when (kind) {
        SpriteKind.TRA -> canvas.vehicle(outline(TRAIN))
        SpriteKind.SHI -> canvas.vehicle(outline(SHIP))
        SpriteKind.AIR -> canvas.vehicle(outline(AIRPLANE))
        SpriteKind.COP -> canvas.helicopter()
        SpriteKind.GOD -> canvas.disaster(outline(MONSTER))
        SpriteKind.TOR -> canvas.disaster(outline(TORNADO))
        SpriteKind.EXP,
        SpriteKind.BUS -> Unit
      }
    }
  }
}

private fun outline(points: FloatArray): Path =
  Path().apply {
    moveTo(points[0], points[1])
    for (index in 2 until points.size step 2) {
      lineTo(points[index], points[index + 1])
    }
    close()
  }

// without smoothing, so that every system draws the same pixels, as sharp as the map below
private fun paint(color: Color, strokeWidth: Float? = null): Paint =
  Paint().also {
    it.isAntiAlias = false
    it.color = color
    if (strokeWidth != null) {
      it.style = PaintingStyle.Stroke
      it.strokeWidth = strokeWidth
      it.strokeJoin = StrokeJoin.Round
    }
  }

private fun Canvas.vehicle(shape: Path) {
  drawPath(shape, paint(Color.Black, 3f))
  drawPath(shape, paint(Color.White))
}

private fun Canvas.disaster(shape: Path) {
  drawPath(shape, paint(Color.Black, 4f))
  drawPath(shape, paint(Color.White, 2f))
  drawPath(shape, paint(DISASTER))
}

// two crossed rotor blades over the cabin, which shows in their middle
private fun Canvas.helicopter() {
  for (paint in listOf(paint(Color.Black, 3.5f), paint(Color.White, 1.5f))) {
    drawLine(Offset(-ROTOR, -ROTOR), Offset(ROTOR, ROTOR), paint)
    drawLine(Offset(ROTOR, -ROTOR), Offset(-ROTOR, ROTOR), paint)
  }
  drawCircle(Offset.Zero, CABIN, paint(Color.Black, 3f))
  drawCircle(Offset.Zero, CABIN, paint(Color.White))
}

private val PULSE_COLOR = Color(0xFFFF4040)

/**
 * Draws the ring of [pulse] around the point [x], [y], [scale] times as large as on a small map at
 * 100 %; it grows and fades, and is gone once nothing is left of it.
 */
internal fun DrawScope.drawPulse(x: Float, y: Float, scale: Float, pulse: MiniMapPulse) {
  if (pulse.opacity() > 0f && pulse.radiusTiles() > 0f) {
    drawCircle(
      PULSE_COLOR.copy(alpha = pulse.opacity()),
      radius = pulse.radiusTiles() * MiniMapScene.TILE_SIZE * scale,
      center = Offset(x, y),
      style = Stroke(width = scale),
    )
  }
}
