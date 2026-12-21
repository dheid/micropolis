package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toArgb
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import kotlin.math.abs
import micropolisj.presentation.client.maplook.effect.MiniMapLook
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val SIZE = 16
private const val PHASE = 1f
private const val BLUE_SHIFT = 0
private const val BYTE = 0xff
private val WATER = Color(red = 30, green = 60, blue = 200)
private val LAND = Color(red = 120, green = 130, blue = 120)

/** Water shimmers in the shader of the small map by a few percent; land does not. */
class MiniMapShimmerRenderingTest {
  @Test
  fun leavesWaterAloneWithoutAPhase() {
    assertThat(pixel(WATER, phase = null)).isEqualTo(WATER.toArgb())
  }

  @Test
  fun changesTheBrightnessOfWater() {
    assertThat(pixel(WATER, PHASE)).isNotEqualTo(pixel(WATER, phase = null))
  }

  @Test
  fun changesTheBrightnessOfWaterByAtMostFivePercent() {
    val shimmered = pixel(WATER, PHASE) shr BLUE_SHIFT and BYTE
    val steady = pixel(WATER, phase = null) shr BLUE_SHIFT and BYTE

    assertThat(abs(shimmered - steady))
      .isLessThanOrEqualTo((steady * MiniMapLook.SHIMMER).toInt() + 1)
  }

  @Test
  fun leavesLandAlone() {
    assertThat(pixel(LAND, PHASE)).isEqualTo(pixel(LAND, phase = null))
  }

  private fun pixel(color: Color, phase: Float?): Int {
    val picture = flat(color)
    val shading = MiniMapShading()
    val scene =
      ImageComposeScene(width = SIZE, height = SIZE) {
        Canvas(Modifier.fillMaxSize()) { shading.draw(this, picture, MiniMapLook.neutral(), phase) }
      }
    val png =
      try {
        checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }
      } finally {
        scene.close()
      }
    return ImageIO.read(ByteArrayInputStream(png.bytes)).getRGB(SIZE / 2, SIZE / 2)
  }

  private fun flat(color: Color): ImageBitmap {
    val bitmap = ImageBitmap(SIZE / 2, SIZE / 2)
    val canvas = androidx.compose.ui.graphics.Canvas(bitmap)
    canvas.drawRect(
      0f,
      0f,
      bitmap.width.toFloat(),
      bitmap.height.toFloat(),
      androidx.compose.ui.graphics.Paint().apply { this.color = color },
    )
    return bitmap
  }
}
