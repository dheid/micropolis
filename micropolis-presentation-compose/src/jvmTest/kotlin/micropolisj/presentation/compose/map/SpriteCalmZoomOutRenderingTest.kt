package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import micropolisj.foundation.view.SpriteKind
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SIZE = 10 * TILE
private const val WIDTH = 48
private const val SMALL_TILE = 6

private fun drawn(tile: Int, calm: Boolean): List<Int> {
  ImageComposeScene(1, 1) {}.close()
  val image: BufferedImage =
    picture(SIZE, SIZE) {
      drawSprites(
        arrayOf(HoveringSprite(SpriteKind.AIR, 1, WIDTH)),
        SpriteImages(),
        tile,
        MapScaling.PIXELATED,
        calmZoomOut = calm,
      )
    }
  return (0 until image.height).flatMap { y ->
    (0 until image.width).map { x -> image.getRGB(x, y) }
  }
}

/** Sprites of a zoomed-out map are averaged by the filter of their draw call, as the tiles are. */
class SpriteCalmZoomOutRenderingTest {
  @Test
  fun `draws a sprite at tiles of sixteen pixels as without the switch`() {
    assertThat(drawn(TILE, true)).isEqualTo(drawn(TILE, false))
  }

  @Test
  fun `draws a sprite at small tiles differently with the switch on`() {
    assertThat(drawn(SMALL_TILE, true)).isNotEqualTo(drawn(SMALL_TILE, false))
  }
}
