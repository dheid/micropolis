package micropolisj.presentation.compose.report

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.ImageBitmap
import java.awt.datatransfer.DataFlavor
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class PictureTest {
  private val image = BufferedImage(3, 2, BufferedImage.TYPE_INT_ARGB)

  @Test
  fun isWrittenAsPng() {
    // registers the graphics of Compose, which a bitmap needs
    ImageComposeScene(1, 1).close()

    val written = ImageIO.read(ByteArrayInputStream(pngOf(ImageBitmap(3, 2))))

    assertThat(written.width to written.height).isEqualTo(3 to 2)
  }

  @Test
  fun isHandedToTheClipboardAsImage() {
    assertThat(PictureSelection(image).getTransferData(DataFlavor.imageFlavor)).isSameAs(image)
  }
}
