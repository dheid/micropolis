package micropolisj.presentation.compose.effect

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val MIDDLE = PICTURE_WIDTH / 2
private const val RADIUS = 38f

/** Half the side of the square of a burst, 1.3 radii, less one pixel. */
private const val EDGE = 48
private const val GOLD = 0xFFFFD27A.toInt()

/** A burst of fireworks drawn on black by its shader. */
class FireworkBurstRenderingTest {
  private fun burst(age: Float): PixelMap =
    pictureWith(emptyList()) {
      drawRect(Color.Black)
      drawBurst(Offset(MIDDLE.toFloat(), MIDDLE.toFloat()), RADIUS, age, GOLD, 3f)
    }

  private fun PixelMap.brightness(x: Int, y: Int): Float =
    this[x, y].let { it.red + it.green + it.blue }

  private fun PixelMap.brightest(): Float =
    (0 until height).maxOf { y -> (0 until width).maxOf { x -> brightness(x, y) } }

  @Test
  fun `leaves the middle darker than the sparks that flew from it`() {
    val picture = burst(0.3f)

    assertThat(picture.brightness(MIDDLE, MIDDLE)).isLessThan(picture.brightest())
  }

  @Test
  fun `leaves the corners of its square black`() {
    val picture = burst(0.3f)

    assertThat(
        listOf(-EDGE, EDGE).flatMap { x ->
          listOf(-EDGE, EDGE).map { y -> picture[MIDDLE + x, MIDDLE + y] }
        }
      )
      .containsOnly(Color.Black)
  }

  @Test
  fun `is gone at the end of its life`() {
    assertThat(burst(1f).brightest()).isZero()
  }
}
