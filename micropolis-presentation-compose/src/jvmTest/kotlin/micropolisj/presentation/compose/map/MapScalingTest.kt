package micropolisj.presentation.compose.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val RED = 0xFFFF0000.toInt()
private const val BLUE = 0xFF0000FF.toInt()
private const val SOURCE_WIDTH = 4

// red, blue, red, blue: every border between two pixels changes the color
private fun stripes(): ImageBitmap {
  val image = ImageBitmap(SOURCE_WIDTH, 1)
  val canvas = Canvas(image)
  for (x in 0 until SOURCE_WIDTH) {
    val paint = Paint().apply { color = Color(if (x % 2 == 0) RED else BLUE) }
    canvas.drawRect(x.toFloat(), 0f, x + 1f, 1f, paint)
  }
  return image
}

// a red pixel and three transparent ones
private fun redDot(): ImageBitmap {
  val image = ImageBitmap(SOURCE_WIDTH, 1)
  Canvas(image).drawRect(0f, 0f, 1f, 1f, Paint().apply { color = Color.Red })
  return image
}

private fun rendered(width: Int, draw: DrawScope.() -> Unit): BufferedImage {
  val composed =
    ImageComposeScene(width = width, height = 1) { Canvas(Modifier.fillMaxSize(), draw) }
  val png =
    try {
      checkNotNull(composed.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }
    } finally {
      composed.close()
    }
  return ImageIO.read(ByteArrayInputStream(png.bytes))
}

// the picture, made inside the composition, drawn [width] pixels wide on a display that scales
private fun scaled(
  width: Int,
  scaling: MapScaling,
  displayScale: Float = 1f,
  picture: () -> ImageBitmap = ::stripes,
): BufferedImage =
  rendered((width * displayScale).toInt()) {
    scale(displayScale, pivot = Offset.Zero) {
      drawPixels(picture(), scaling, dstSize = IntSize(width, 1))
    }
  }

private fun row(image: BufferedImage): List<Int> = (0 until image.width).map { image.getRGB(it, 0) }

/**
 * Smooth scaling keeps the pixels of the map crisp and smooths only the borders between them, so
 * that uneven zoom factors give no pixels of uneven size and no blur.
 */
class MapScalingTest {
  @Test
  fun blursNothingAtWholeFactors() {
    val drawn = scaled(SOURCE_WIDTH * 2, MapScaling.SMOOTH)

    assertThat(row(drawn)).containsExactly(RED, RED, BLUE, BLUE, RED, RED, BLUE, BLUE)
  }

  @Test
  fun keepsTheMiddleOfAPixelUnblendedAtUnevenFactors() {
    // at 1.5 the third pixel of the screen lies in the middle of the second pixel of the picture
    val drawn = scaled(SOURCE_WIDTH * 3 / 2, MapScaling.SMOOTH)

    assertThat(drawn.getRGB(2, 0)).isEqualTo(BLUE)
  }

  @Test
  fun smoothsTheBorderBetweenTwoPixelsAtUnevenFactors() {
    // at 1.5 the second pixel of the screen lies on the border of the first two of the picture
    val drawn = scaled(SOURCE_WIDTH * 3 / 2, MapScaling.SMOOTH)

    assertThat(drawn.getRGB(1, 0)).isNotIn(RED, BLUE)
  }

  @Test
  fun countsTheScaleOfTheDisplay() {
    // drawn at the size of the picture on a display that scales by 1.5
    val drawn = scaled(SOURCE_WIDTH, MapScaling.SMOOTH, displayScale = 1.5f)

    assertThat(drawn.getRGB(2, 0)).isEqualTo(BLUE)
  }

  @Test
  fun keepsTheNearestNeighborWithoutSmoothScaling() {
    val drawn = scaled(SOURCE_WIDTH * 3 / 2, MapScaling.PIXELATED)

    assertThat(row(drawn)).containsOnly(RED, BLUE)
  }

  @Test
  fun keepsTransparentPixelsTransparent() {
    val drawn = scaled(SOURCE_WIDTH * 3 / 2, MapScaling.SMOOTH, picture = ::redDot)

    assertThat(drawn.getRGB(drawn.width - 1, 0) ushr 24).isZero()
  }

  @Test
  fun drawsTheChosenPartAtTheChosenPlace() {
    val drawn =
      rendered(2) {
        drawRect(Color.Red, size = Size(1f, 1f))
        drawPixels(
          stripes(),
          MapScaling.SMOOTH,
          srcOffset = IntOffset(1, 0),
          srcSize = IntSize(1, 1),
          dstOffset = IntOffset(1, 0),
        )
      }

    assertThat(row(drawn)).containsExactly(RED, BLUE)
  }
}
