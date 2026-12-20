package micropolisj.presentation.compose.minimap

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import micropolisj.presentation.client.minimap.MiniMapShade
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The sections of an overlay become one picture with a pixel per section. */
class OverlayPictureTest {
  private val red = 0xffff0000.toInt()

  @BeforeEach
  fun openScene() {
    ImageComposeScene(1, 1) {}.close()
  }

  @Test
  fun `no shades make no picture`() {
    assertThat(overlayPicture(emptyList())).isNull()
  }

  @Test
  fun `the picture has a pixel per section`() {
    val picture = overlayPicture(listOf(MiniMapShade(4, 8, 4, red)))!!

    assertThat(picture.width to picture.height).isEqualTo(2 to 3)
  }

  @Test
  fun `a section is an opaque pixel`() {
    val picture = overlayPicture(listOf(MiniMapShade(4, 8, 4, red)))!!

    assertThat(picture.toPixelMap()[1, 2]).isEqualTo(Color.Red)
  }

  @Test
  fun `a place without section is transparent`() {
    val picture = overlayPicture(listOf(MiniMapShade(4, 8, 4, red)))!!

    assertThat(picture.toPixelMap()[0, 0].alpha).isEqualTo(0f)
  }

  @Test
  fun `sections of different sizes are refused`() {
    assertThatThrownBy {
        overlayPicture(listOf(MiniMapShade(0, 0, 4, red), MiniMapShade(4, 0, 2, red)))
      }
      .isInstanceOf(IllegalArgumentException::class.java)
  }
}
