package micropolisj.presentation.compose.effect

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

class SmogPictureTest {
  companion object {
    // Compose registers its graphics with the first scene; a picture made before fails
    @BeforeAll @JvmStatic fun registerGraphics() = ImageComposeScene(1, 1) {}.close()
  }

  private fun pictureOf(value: Int): ImageBitmap? =
    smogPicture(FakePollution(6, 4) { _, _ -> value })

  @Test
  fun `makes no picture of clean air`() {
    assertThat(pictureOf(0)).isNull()
  }

  @Test
  fun `makes a picture with a pixel for each cell`() {
    val picture = checkNotNull(pictureOf(255))

    assertThat(picture.width to picture.height).isEqualTo(6 to 4)
  }

  @Test
  fun `tints a polluted cell with a translucent gray`() {
    val color = checkNotNull(pictureOf(255)).toPixelMap()[0, 0]

    assertThat((color.alpha * 255).toInt()).isEqualTo(96)
  }
}
