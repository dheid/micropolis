package micropolisj.presentation.compose.map

import java.awt.image.BufferedImage
import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.maplook.motion.curve.SpritePose
import micropolisj.presentation.client.maplook.motion.curve.SpritePoses
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SIZE = 10 * TILE
private const val WIDTH = 48
private const val CRUISE = 12f
private const val PLACE = HoveringSprite.POSITION.toFloat()

private fun airplane(frame: Int = 1) = HoveringSprite(SpriteKind.AIR, frame, WIDTH)

private fun posed(
  x: Float = PLACE,
  frame: Int = 1,
  turn: Float = 0f,
  altitude: Float = CRUISE,
) = SpritePoses { _, _ -> SpritePose(x, PLACE, frame, turn, altitude) }

private fun drawn(
  poses: SpritePoses,
  sprite: SpriteView = airplane(),
  heightScale: Boolean = false,
): List<Int> {
  registerGraphics()
  return pixelsOf(
    picture(SIZE, SIZE) {
      drawSprites(
        arrayOf(sprite),
        SpriteImages(),
        TILE,
        MapScaling.PIXELATED,
        heightScale = heightScale,
        poses = poses,
      )
    }
  )
}

private fun shadow(poses: SpritePoses, kind: SpriteShadow = SpriteShadow.HARD): List<Int> {
  registerGraphics()
  return pixelsOf(
    picture(SIZE, SIZE) {
      drawSpriteShadows(
        arrayOf(airplane()),
        SpriteImages(),
        TILE,
        MapScaling.PIXELATED,
        kind,
        poses = poses,
      )
    }
  )
}

private fun pixelsOf(image: BufferedImage): List<Int> =
  image.getRGB(0, 0, SIZE, SIZE, null, 0, SIZE).toList()

private val straight = SpritePoses(SpritePoses::straight)

/** The sprites and their shadows are drawn as their pose says. */
class SpritePoseRenderingTest {
  @Test
  fun `turns the picture`() {
    assertThat(drawn(posed(turn = 20f))).isNotEqualTo(drawn(straight))
  }

  @Test
  fun `draws the picture of the pose at the place of the pose`() {
    val elsewhere = drawn(posed(x = PLACE + 16, frame = 3))

    assertThat(elsewhere).isNotEqualTo(drawn(straight, airplane(3))).isNotEqualTo(drawn(straight))
  }

  @Test
  fun `draws an unturned pose at the own place of the sprite as before`() {
    assertThat(drawn(posed(frame = 3))).isEqualTo(drawn(straight, airplane(3)))
  }

  @Test
  fun `takes the size from the altitude of the pose`() {
    assertThat(drawn(posed(altitude = 0f), heightScale = true)).isEqualTo(drawn(straight))
  }

  @Test
  fun `casts the shadow from the place of the pose`() {
    assertThat(shadow(posed(x = PLACE + 16))).isNotEqualTo(shadow(straight))
  }

  @Test
  fun `turns the shadow`() {
    assertThat(shadow(posed(turn = 20f), SpriteShadow.SOFT))
      .isNotEqualTo(shadow(straight, SpriteShadow.SOFT))
  }

  @Test
  fun `casts no shadow of a pose on the ground`() {
    assertThat(shadow(posed(altitude = 0f))).containsOnly(0)
  }
}
