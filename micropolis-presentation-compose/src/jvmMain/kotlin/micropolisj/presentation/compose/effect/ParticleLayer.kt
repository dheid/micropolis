package micropolisj.presentation.compose.effect

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.client.particle.ParticleSource

/** The edge of a tile in the pixels that the size of a particle is given in. */
private const val TILE_PIXELS = 16f

/**
 * The particles of the source [field] over the map, as squares that grow with [tileSize]. They move
 * and ask for frames only while there is a field and it is [running] and not settled; a change of
 * [wake] starts the frames again after the field settled. The layer takes no input and says nothing
 * to a screen reader, because it is decoration.
 */
@Composable
internal fun ParticleLayer(
  field: ParticleSource?,
  running: Boolean,
  tileSize: Int,
  modifier: Modifier = Modifier,
  wake: Any? = null,
) {
  val updates = remember { mutableIntStateOf(0) }
  val paint = remember { Paint().apply { isAntiAlias = false } }
  LaunchedEffect(field, running, wake) {
    if (field == null || !running) return@LaunchedEffect
    val clock = ParticleClock()
    while (!field.isSettled()) {
      val millis = withFrameNanos(clock::millisDue)
      if (millis > 0) {
        field.advance(millis)
        updates.intValue++
      }
    }
  }
  Canvas(modifier.fillMaxSize()) {
    // read so that each update draws anew
    updates.intValue
    drawIntoCanvas { canvas ->
      field?.forEach { x, y, dot, argb ->
        val left = x * size.width
        val top = y * size.height
        val edge = dot * tileSize / TILE_PIXELS
        paint.color = Color(argb)
        canvas.drawRect(left, top, left + edge, top + edge, paint)
      }
    }
  }
}
