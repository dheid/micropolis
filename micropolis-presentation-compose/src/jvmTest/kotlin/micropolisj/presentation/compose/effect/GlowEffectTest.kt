package micropolisj.presentation.compose.effect

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val ROW = 50
private const val NEXT_TO_THE_LIGHT = 54
private const val SIX_PIXELS_AWAY = 59
private const val FAR = 10

/** The glow lets the bright pixels of a black picture shine onto their surroundings. */
class GlowEffectTest {
  private val plain = lamp(Color.White, emptyList())
  private val glowing = lamp(Color.White, listOf(glowEffect()))

  private fun lamp(light: Color, effects: List<MapPostEffect>): PixelMap =
    pictureWith(effects) {
      drawRect(Color.Black)
      drawRect(light, Offset(46f, 46f), Size(8f, 8f))
    }

  private fun brightness(color: Color): Float = color.red + color.green + color.blue

  private fun PixelMap.pixels(): List<Color> = (0 until height).flatMap { row(it) }

  @Test
  fun `lights a dark pixel next to a white one`() {
    assertThat(brightness(glowing[NEXT_TO_THE_LIGHT, ROW]))
      .isGreaterThan(brightness(plain[NEXT_TO_THE_LIGHT, ROW]))
  }

  @Test
  fun `reaches six pixels far`() {
    assertThat(brightness(glowing[SIX_PIXELS_AWAY, ROW]))
      .isGreaterThan(brightness(plain[SIX_PIXELS_AWAY, ROW]))
  }

  @Test
  fun `is warm`() {
    val pixel = glowing[NEXT_TO_THE_LIGHT, ROW]

    assertThat(pixel.red - plain[NEXT_TO_THE_LIGHT, ROW].red)
      .isGreaterThan(pixel.blue - plain[NEXT_TO_THE_LIGHT, ROW].blue)
  }

  @Test
  fun `leaves a pixel far from any light alone`() {
    assertThat(glowing[FAR, FAR]).isEqualTo(plain[FAR, FAR])
  }

  @Test
  fun `makes no pixel darker`() {
    assertThat(glowing.pixels().zip(plain.pixels())).allMatch { (with, without) ->
      with.red >= without.red && with.green >= without.green && with.blue >= without.blue
    }
  }

  @Test
  fun `does not let a dim light glow`() {
    val dim = Color(0xff909090)

    assertThat(lamp(dim, listOf(glowEffect())).pixels()).isEqualTo(lamp(dim, emptyList()).pixels())
  }
}
