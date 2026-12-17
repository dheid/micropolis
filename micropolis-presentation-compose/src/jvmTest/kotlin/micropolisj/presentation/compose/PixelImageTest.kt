package micropolisj.presentation.compose

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.ImageBitmap
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val SCALE = 3
private const val ICON = "/game-images/icons/icdozr.png"

class PixelImageTest {
  @Test
  fun readsTheIconAtItsOriginalSize() {
    val icon: ImageBitmap = loadGameImage(ICON)

    assertThat(icon.width to icon.height).isEqualTo(34 to 34)
  }

  @Test
  fun drawsTheIconScaledByThreeLikeTheStoredPicture() {
    val image = render(loadGameImage(ICON))

    assertThat(GoldenImage("compose-icon-x3").mismatch(image)).isEmpty()
  }

  @Test
  fun blendsNoPixelsWhenScaling() {
    val image = render(loadGameImage(ICON))
    val original: BufferedImage = ImageIO.read(PixelImageTest::class.java.getResource(ICON))

    val blended =
      (0 until image.height).sumOf { y ->
        (0 until image.width).count { x ->
          image.getRGB(x, y) != original.getRGB(x / SCALE, y / SCALE)
        }
      }

    assertThat(blended).isZero()
  }

  private fun render(icon: ImageBitmap): BufferedImage {
    val side = icon.width * SCALE
    val scene = ImageComposeScene(width = side, height = side) { PixelImage(icon, SCALE) }
    val png =
      try {
        checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }
      } finally {
        scene.close()
      }
    return ImageIO.read(ByteArrayInputStream(png.bytes))
  }
}
