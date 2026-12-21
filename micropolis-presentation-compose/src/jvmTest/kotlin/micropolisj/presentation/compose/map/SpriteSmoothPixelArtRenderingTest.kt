package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import micropolisj.foundation.view.SpriteKind
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 48
private const val LARGE_TILE = 64

private fun drawn(tile: Int, smooth: Boolean): List<Int> {
  ImageComposeScene(1, 1) {}.close()
  val size = 10 * tile
  val image: BufferedImage =
    picture(size, size) {
      drawSprites(
        arrayOf(HoveringSprite(SpriteKind.AIR, 1, WIDTH)),
        SpriteImages(),
        tile,
        MapScaling.SMOOTH,
        smoothPixelArt = smooth,
      )
    }
  return (0 until image.height).flatMap { y ->
    (0 until image.width).map { x -> image.getRGB(x, y) }
  }
}

/** Sprites of a zoomed-in map are upscaled by a shader of their own, as the tiles are. */
class SpriteSmoothPixelArtRenderingTest {
  @Test
  fun `draws a sprite at tiles of sixteen pixels as without the switch`() {
    assertThat(drawn(TILE, true)).isEqualTo(drawn(TILE, false))
  }

  @Test
  fun `draws a sprite at large tiles differently with the switch on`() {
    assertThat(drawn(LARGE_TILE, true)).isNotEqualTo(drawn(LARGE_TILE, false))
  }
}
