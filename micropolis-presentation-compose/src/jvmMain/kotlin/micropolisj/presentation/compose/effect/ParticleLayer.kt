package micropolisj.presentation.compose.effect

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import kotlinx.coroutines.delay
import micropolisj.presentation.client.maplook.effect.EffectBeat
import micropolisj.presentation.client.maplook.effect.FrameProbe
import micropolisj.presentation.client.particle.ParticleSource

/** The edge of a tile in the pixels that the size of a particle is given in. */
private const val TILE_PIXELS = 16f

/**
 * The particles of the source [field] over the map, as squares that grow with [tileSize]. They move
 * and ask for frames only while there is a field and it is [running] and not settled; a change of
 * [wake] starts the frames again after the field settled. A settled field that says when it needs
 * frames again (`nextChangeInMillis`) is waited for with one delay and no frame, [nowMillis] tells
 * how long the wait lasted if a wake cuts it short. The layer takes no input and says nothing to a
 * screen reader, because it is decoration.
 *
 * It sleeps between the beats that the effects share (`EffectBeat`) and asks only for the frames it
 * uses. Every one of them is reported to [onFrame] with the time of the frame clock in nanoseconds,
 * and [onRest] says that the next one does not follow directly, which is how the speed of the
 * frames is measured without a loop of its own: the `FrameProbe` asks for a burst of frames at the
 * start and for a pair now and then.
 */
@Composable
internal fun ParticleLayer(
  field: ParticleSource?,
  running: Boolean,
  tileSize: Int,
  modifier: Modifier = Modifier,
  wake: Any? = null,
  nowMillis: () -> Long = ::systemMillis,
  onFrame: (Long) -> Unit = {},
  onRest: () -> Unit = {},
) {
  val updates = remember { mutableIntStateOf(0) }
  val paint = remember { Paint().apply { isAntiAlias = false } }
  val reportFrame by rememberUpdatedState(onFrame)
  val reportRest by rememberUpdatedState(onRest)
  val probe = remember { FrameProbe() }
  // kept while the effect starts again, so that a wake-up between two beats loses no time
  val clock = remember(field, running) { ParticleClock() }
  val speed = LocalEffectSpeed.current
  LaunchedEffect(field, running, wake, speed) {
    if (field == null || !running) return@LaunchedEffect
    rest(probe, reportRest)
    while (true) {
      if (field.isSettled()) {
        // no frame while it rests: one delay up to the time it needs frames again, if it says so
        clock.reset()
        rest(probe, reportRest)
        val due = field.nextChangeInMillis()
        if (!due.isPresent) return@LaunchedEffect
        waitFor(field, due.asLong, nowMillis)
        updates.intValue++
        continue
      }
      var isMeasuring = false
      val frame = withFrameNanos { now ->
        reportFrame(now)
        isMeasuring = probe.wantsFollower(now)
        val millis = clock.millisDue(now)
        if (millis > 0) {
          repeat(speed) { field.advance(millis) }
          updates.intValue++
        }
        now
      }
      if (!isMeasuring && !field.isSettled()) {
        rest(probe, reportRest)
        delay(EffectBeat.delayMillis(frame, EffectBeat.BEATS_PER_SECOND))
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

/** The next frame of the layer does not follow the last one directly. */
private fun rest(probe: FrameProbe, onRest: () -> Unit) {
  probe.rest()
  onRest()
}

/**
 * Waits for [dueMillis] without a frame and tells [field] how long it waited, also if the wait is
 * cut short, so that a wake-up of the layer does not make a source wait the full time again.
 */
private suspend fun waitFor(field: ParticleSource, dueMillis: Long, nowMillis: () -> Long) {
  val startedAt = nowMillis()
  try {
    delay(dueMillis)
  } finally {
    val waited = (nowMillis() - startedAt).coerceIn(0, dueMillis)
    if (waited > 0) field.advance(waited.toInt())
  }
}

private fun systemMillis(): Long = System.nanoTime() / NANOS_PER_MILLISECOND

private const val NANOS_PER_MILLISECOND = 1_000_000L
