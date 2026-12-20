package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import micropolisj.foundation.view.SpriteKind
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SIZE = 10 * TILE
private const val WIDTH = 48

private fun airplane(frame: Int) = HoveringSprite(SpriteKind.AIR, frame, WIDTH)

private fun drawn(sprite: HoveringSprite, heightScale: Boolean): BufferedImage {
  ImageComposeScene(1, 1) {}.close()
  return picture(SIZE, SIZE) {
    drawSprites(
      arrayOf(sprite),
      SpriteImages(),
      TILE,
      MapScaling.PIXELATED,
      heightScale = heightScale,
    )
  }
}

/** The columns that hold a pixel that is not transparent. */
private fun covered(image: BufferedImage): IntRange {
  val columns =
    (0 until image.width).filter { x ->
      (0 until image.height).any { y -> image.getRGB(x, y) ushr 24 != 0 }
    }
  return columns.first()..columns.last()
}

private fun pixelsOf(image: BufferedImage): List<Int> =
  (0 until image.height).flatMap { y -> (0 until image.width).map { x -> image.getRGB(x, y) } }

/** Flying sprites look larger the higher they fly. */
class SpriteHeightScaleRenderingTest {
  @Test
  fun coversAWiderAreaForACruisingAirplane() {
    val cruising = covered(drawn(airplane(1), heightScale = true)).count()
    val grounded = covered(drawn(airplane(1), heightScale = false)).count()

    assertThat(cruising).isGreaterThan(grounded)
  }

  @Test
  fun growsTheAirplaneAroundTheSamePoint() {
    val plain = covered(drawn(airplane(1), heightScale = false))
    val grown = covered(drawn(airplane(1), heightScale = true))

    assertThat(plain.first + plain.last)
      .isBetween(grown.first + grown.last - 2, grown.first + grown.last + 2)
  }

  @Test
  fun drawsEverySpriteAsBeforeWithTheSwitchOff() {
    val onForAShip = drawn(HoveringSprite(SpriteKind.SHI, 1, WIDTH), heightScale = true)
    val shipOff = drawn(HoveringSprite(SpriteKind.SHI, 1, WIDTH), heightScale = false)

    assertThat(pixelsOf(onForAShip)).isEqualTo(pixelsOf(shipOff))
  }
}
