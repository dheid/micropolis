package micropolisj.presentation.compose.effect

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap

internal const val PICTURE_WIDTH = 100
internal const val PICTURE_HEIGHT = 100
private const val STRIPE = 4

/** The upper half of the middle rows is gray, the lower half a color. */
internal const val GRAY_ROW = 45
internal const val COLOR_ROW = 55

private val GRAY = Color(0xff808080)
private val GREEN = Color(0xff408040)
private val SAND = Color(0xffc08040)

/** Stripes of two colors at the top and the bottom, a gray and a green band in the middle. */
internal fun stripes(effects: List<MapPostEffect>): PixelMap =
  pictureWith(effects) {
    for (x in 0 until PICTURE_WIDTH step STRIPE) {
      val color = if (x / STRIPE % 2 == 0) SAND else Color.Black
      drawRect(color, Offset(x.toFloat(), 0f), Size(STRIPE.toFloat(), size.height))
    }
    drawRect(GRAY, Offset(0f, 40f), Size(size.width, 10f))
    drawRect(GREEN, Offset(0f, 50f), Size(size.width, 10f))
  }

/** The picture of [content] with the [effects] over it. */
internal fun pictureWith(effects: List<MapPostEffect>, content: DrawScope.() -> Unit): PixelMap {
  val scene =
    ImageComposeScene(PICTURE_WIDTH, PICTURE_HEIGHT) {
      val layer =
        if (effects.isEmpty()) Modifier
        else Modifier.graphicsLayer { renderEffect = renderEffectOf(effects, size) }
      Canvas(Modifier.fillMaxSize().then(layer), content)
    }
  return try {
    scene.render().toComposeImageBitmap().toPixelMap()
  } finally {
    scene.close()
  }
}

/** The pixels of the row [y]. */
internal fun PixelMap.row(y: Int): List<Color> = (0 until width).map { this[it, y] }
