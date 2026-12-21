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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import java.time.Duration
import micropolisj.presentation.client.maplook.FireworkShow
import micropolisj.presentation.compose.map.FIREWORK_BURST
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

/** How far the sparks of a burst fly, as a share of the smaller side of the view. */
private const val BURST_REACH = 0.16f

/** The side of the square of a burst in radii, wide enough that no spark is cut off. */
private const val SQUARE_RADII = 2.6f

private val burstEffect by lazy { RuntimeEffect.makeForShader(FIREWORK_BURST) }

/**
 * One burst around [center], its sparks flying [radius] pixels, at the [age] from 0 to 1 of its
 * life; its light adds to what lies below.
 */
internal fun DrawScope.drawBurst(
  center: Offset,
  radius: Float,
  age: Float,
  argb: Int,
  seed: Float,
) {
  val color = Color(argb)
  val builder = RuntimeShaderBuilder(burstEffect)
  builder.uniform("center", center.x, center.y)
  builder.uniform("radius", radius)
  builder.uniform("age", age)
  builder.uniform("color", color.red, color.green, color.blue, color.alpha)
  builder.uniform("seed", seed)
  val paint =
    Paint().apply {
      shader = builder.makeShader().asComposeShader()
      blendMode = BlendMode.Plus
    }
  drawIntoCanvas { it.drawRect(Rect(center, radius * SQUARE_RADII / 2), paint) }
}

/**
 * The fireworks of [show] over the map. It asks for frames only while there is a show and calls
 * [onOver] after its last burst; it takes no input and says nothing to a screen reader, because it
 * is decoration.
 */
@Composable
internal fun FireworksLayer(
  show: FireworkShow?,
  onOver: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val millis = remember(show) { mutableIntStateOf(0) }
  val over by rememberUpdatedState(onOver)
  val speed = LocalEffectSpeed.current
  LaunchedEffect(show, speed) {
    if (show == null) return@LaunchedEffect
    val start = withFrameNanos { it }
    while (!show.isOver(millis.intValue)) {
      millis.intValue = withFrameNanos { speed * Duration.ofNanos(it - start).toMillis().toInt() }
    }
    over()
  }
  Canvas(modifier.fillMaxSize()) {
    if (show == null) return@Canvas
    val radius = size.minDimension * BURST_REACH
    show.bursts.forEach { burst ->
      val age = burst.ageAt(millis.intValue)
      if (age >= 0) {
        val center = Offset(burst.x * size.width, burst.y * size.height)
        drawBurst(center, radius, age, burst.argb, burst.seed)
      }
    }
  }
}
