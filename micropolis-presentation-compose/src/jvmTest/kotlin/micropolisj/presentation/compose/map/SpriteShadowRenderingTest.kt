package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import java.awt.Point
import java.awt.image.BufferedImage
import java.util.Random
import micropolisj.foundation.view.SpriteKind
import micropolisj.gameplay.City
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SIZE = 10 * TILE
private const val HELICOPTER_WIDTH = 32
private const val AIRPLANE_WIDTH = 48
private const val HELICOPTER_ALTITUDE = 8

private val helicopter = HoveringSprite(SpriteKind.COP, 1, HELICOPTER_WIDTH)

/** Bare ground, so that only the shadow and the sprite change its pixels. */
private fun ground(): MapLayer = layerOf(City(Random(7))).also { it.drawAll() }

private fun drawnWith(sprite: HoveringSprite, shadow: SpriteShadow): BufferedImage =
  rendered(
    sceneOf(ground(), sprites = arrayOf(sprite), spriteShadows = shadow),
    SIZE,
    SIZE,
  )

private fun brightness(image: BufferedImage, at: Point): Int {
  val rgb = image.getRGB(at.x, at.y)
  return (rgb shr 16 and 0xFF) + (rgb shr 8 and 0xFF) + (rgb and 0xFF)
}

/**
 * The ground pixel under the moved shadow of the lowest opaque pixel of the helicopter, so that
 * neither it nor the one below is covered by the helicopter itself.
 */
private fun underTheShadowEdge(): Point {
  ImageComposeScene(1, 1) {}.close()
  val picture: ImageBitmap = checkNotNull(SpriteImages().frame(SpriteKind.COP, 0))
  val pixels = picture.toPixelMap()
  val lowest =
    (picture.height - 1 downTo 0)
      .asSequence()
      .flatMap { y -> (0 until picture.width).asSequence().map { x -> Point(x, y) } }
      .first { pixels[it.x, it.y].alpha == 1f }
  val corner = HoveringSprite.POSITION - HELICOPTER_WIDTH / 2
  return Point(
    corner + lowest.x + HELICOPTER_ALTITUDE,
    corner + lowest.y + HELICOPTER_ALTITUDE,
  )
}

/** How opaque the shadow alone is in the middle of an airplane showing [frame]. */
private fun shadowInTheMiddle(frame: Int, altitude: Int): Int {
  ImageComposeScene(1, 1) {}.close()
  val airplane = HoveringSprite(SpriteKind.AIR, frame, AIRPLANE_WIDTH)
  val alone =
    picture(SIZE, SIZE) {
      drawSpriteShadows(
        arrayOf(airplane),
        SpriteImages(),
        TILE,
        MapScaling.PIXELATED,
        SpriteShadow.SOFT,
      )
    }
  val middle = HoveringSprite.POSITION + altitude
  return alone.getRGB(middle, middle) ushr 24
}

/** The flying sprites cast a shadow that shows how high they are. */
class SpriteShadowRenderingTest {
  @Test
  fun darkensTheGroundBelowAndRightOfAHelicopter() {
    val at = underTheShadowEdge()

    assertThat(brightness(drawnWith(helicopter, SpriteShadow.HARD), at))
      .isLessThan(brightness(drawnWith(helicopter, SpriteShadow.NONE), at))
  }

  @Test
  fun keepsTheHardShadowSharpAtItsOutline() {
    val at = underTheShadowEdge().apply { translate(0, 1) }

    assertThat(brightness(drawnWith(helicopter, SpriteShadow.HARD), at))
      .isEqualTo(brightness(drawnWith(helicopter, SpriteShadow.NONE), at))
  }

  @Test
  fun darkensTheGroundUnderTheSoftShadow() {
    val at = underTheShadowEdge()

    assertThat(brightness(drawnWith(helicopter, SpriteShadow.SOFT), at))
      .isLessThan(brightness(drawnWith(helicopter, SpriteShadow.NONE), at))
  }

  @Test
  fun fadesTheSoftShadowOutBeyondItsOutline() {
    val inside = underTheShadowEdge()
    val outside = Point(inside.x, inside.y + 1)
    val soft = drawnWith(helicopter, SpriteShadow.SOFT)

    assertThat(brightness(soft, outside))
      .isGreaterThan(brightness(soft, inside))
      .isLessThan(brightness(drawnWith(helicopter, SpriteShadow.NONE), outside))
  }

  @Test
  fun castsAFainterShadowTheHigherTheAirplaneIs() {
    assertThat(shadowInTheMiddle(11, 3)).isGreaterThan(shadowInTheMiddle(3, 12))
  }

  @Test
  fun castsNoShadowOfATrain() {
    val train = HoveringSprite(SpriteKind.TRA, 1, HELICOPTER_WIDTH)

    assertThat(pixels(drawnWith(train, SpriteShadow.SOFT)))
      .isEqualTo(pixels(drawnWith(train, SpriteShadow.NONE)))
  }

  @Test
  fun castsTheShadowOfAGlidingAirplaneWhereItIsDrawn() {
    assertThat(pixels(shadowOf(GlidingSprite(64, 96), 500)))
      .isEqualTo(pixels(shadowOf(GlidingSprite(80, 80), 1000)))
  }

  private fun shadowOf(sprite: GlidingSprite, glidePermille: Int): BufferedImage {
    ImageComposeScene(1, 1) {}.close()
    return picture(SIZE, SIZE) {
      drawSpriteShadows(
        arrayOf(sprite),
        SpriteImages(),
        TILE,
        MapScaling.PIXELATED,
        SpriteShadow.HARD,
        glidePermille,
      )
    }
  }

  private fun pixels(image: BufferedImage): IntArray = image.getRGB(0, 0, SIZE, SIZE, null, 0, SIZE)
}
