package micropolisj.presentation.compose.map

import java.awt.image.BufferedImage
import micropolisj.foundation.view.SpriteKind
import micropolisj.presentation.client.maplook.GraphicsSet
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 10 * FINE_TILE
private const val WIDTH = 32

/** Where the sprite starts at tiles of 32 pixels: it is 32 units wide around unit 80. */
private const val CORNER = 128
private const val DARK = 24

/** A sprite covers the same part of the map whatever the pixels of its picture. */
class FineSpritesRenderingTest {
  private fun train(
    set: GraphicsSet,
    tile: Int,
    frame: Int = 1,
    scaling: MapScaling = MapScaling.PIXELATED,
    smoothPixelArt: Boolean = false,
  ): BufferedImage =
    picture(VIEW, VIEW) {
      drawSprites(
        arrayOf(HoveringSprite(SpriteKind.TRA, frame, WIDTH)),
        SpriteImages(set),
        tile,
        scaling,
        smoothPixelArt = smoothPixelArt,
      )
    }

  private fun shadow(set: GraphicsSet, kind: SpriteShadow): IntArray =
    picture(VIEW, VIEW) {
        drawSpriteShadows(
          arrayOf(HoveringSprite(SpriteKind.COP, 1, WIDTH)),
          SpriteImages(set),
          FINE_TILE,
          MapScaling.PIXELATED,
          kind,
        )
      }
      .square(0, 0, VIEW)

  // the color of a nearly transparent pixel is only what rounding left of it
  private fun opacity(pixels: IntArray): IntArray =
    IntArray(pixels.size) { pixels[it] ushr Byte.SIZE_BITS * 3 }

  private fun coveredPixels(picture: BufferedImage): Int =
    picture.square(0, 0, VIEW).count { it != 0 }

  /** Whether the light column of the sprite of [frame] shows on every row at tiles of [tile]. */
  private fun hasItsLine(frame: Int, tile: Int): Boolean {
    val picture = train(lineSet, tile, frame)
    val start = CORNER * tile / FINE_TILE
    return (start until start + 2 * tile).all { y ->
      (start until start + 2 * tile).any { x -> picture.channels(x, y)[0] > DARK }
    }
  }

  @Test
  fun `a sprite of the set shows each of its pixels`() {
    assertThat(train(fineSet, FINE_TILE).square(CORNER, CORNER, FINE_TILE))
      .isEqualTo(quarters(FINE_TILE))
  }

  @Test
  fun `a sprite with twice the pixels covers two by two tiles as the classic one`() {
    assertThat(coveredPixels(train(fineSet, FINE_TILE))).isEqualTo(4 * FINE_TILE * FINE_TILE)
  }

  @Test
  fun `a line of a sprite does not break at half the size`() {
    assertThat(listOf(1, 2).filterNot { hasItsLine(it, 16) }).isEmpty()
  }

  @Test
  fun `a line of a sprite does not break at a quarter of the size`() {
    assertThat(listOf(1, 2).filterNot { hasItsLine(it, 8) }).isEmpty()
  }

  @Test
  fun `the smooth pixel art waits until a sprite is larger than its picture`() {
    assertThat(train(fineSet, 24, scaling = MapScaling.SMOOTH, smoothPixelArt = true).square())
      .isEqualTo(train(fineSet, 24, scaling = MapScaling.SMOOTH).square())
  }

  @Test
  fun `the hard shadow lies where the classic one does`() {
    assertThat(shadow(fineSet, SpriteShadow.HARD))
      .isEqualTo(shadow(GraphicsSet.classic(), SpriteShadow.HARD))
  }

  @Test
  fun `the soft shadow is as wide as the classic one`() {
    val fine = opacity(shadow(fineSet, SpriteShadow.SOFT))
    val classic = opacity(shadow(GraphicsSet.classic(), SpriteShadow.SOFT))

    assertThat(largestDifference(fine, classic)).isLessThanOrEqualTo(ROUNDING)
  }

  private fun BufferedImage.square(): IntArray = square(0, 0, VIEW)

  private companion object {
    /**
     * The filter mixes doubled pixels over half the distance, which is up to 12 of the opacity; a
     * blur of half the width is 30 off.
     */
    const val ROUNDING = 16
  }
}
