package micropolisj.presentation.compose

import androidx.compose.ui.ImageComposeScene
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

class TileSwatchRenderingTest {
  @Test
  fun drawsTheStoredSwatch() {
    val scene = ImageComposeScene(width = 32, height = 32) { TileSwatch() }
    val png = scene.render().encodeToData(EncodedImageFormat.PNG)!!.bytes
    scene.close()

    val image = ImageIO.read(ByteArrayInputStream(png))

    assertThat(GoldenImage("compose-swatch").mismatch(image)).isEmpty()
  }
}
