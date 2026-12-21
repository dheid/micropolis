package micropolisj.presentation.compose.map

import androidx.compose.ui.unit.IntOffset
import java.awt.image.BufferedImage
import micropolisj.presentation.client.maplook.light.DayPhase
import micropolisj.presentation.client.maplook.light.LightMix
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 17 * TILE
private const val HEIGHT = 7 * TILE
private const val COLOR_MASK = 0xff
private const val RED_SHIFT = 16

/** The tile shader blends the atlases of two phases of the day, so a step costs no new layer. */
class DayLightShaderTest {
  private val layer = layerOf(builtCity())

  private fun drawn(light: LightMix?): BufferedImage {
    val origin = IntOffset(17 * TILE, 22 * TILE)
    val scene =
      sceneOf(layer, origin = origin, sprites = emptyArray(), tilesByShader = true, light = light)
    return rendered(scene, WIDTH, HEIGHT)
  }

  private fun pixels(light: LightMix?): IntArray =
    drawn(light).getRGB(0, 0, WIDTH, HEIGHT, null, 0, WIDTH)

  private fun warmth(light: LightMix?): Int =
    pixels(light).sumOf { (it shr RED_SHIFT and COLOR_MASK) - (it and COLOR_MASK) }

  @Test
  fun `the middle of the day looks like no light`() {
    assertThat(pixels(LightMix(DayPhase.DAY, DayPhase.DAY, 0))).isEqualTo(pixels(null))
  }

  @Test
  fun `dusk is warmer than day`() {
    assertThat(warmth(LightMix(DayPhase.DUSK, DayPhase.DUSK, 0))).isGreaterThan(warmth(null))
  }

  @Test
  fun `halfway from day to dusk is warmer than day and cooler than dusk`() {
    assertThat(warmth(LightMix(DayPhase.DAY, DayPhase.DUSK, 500)))
      .isBetween(warmth(null), warmth(LightMix(DayPhase.DUSK, DayPhase.DUSK, 0)))
  }

  @Test
  fun `the night is darker than day`() {
    assertThat(pixels(LightMix(DayPhase.NIGHT, DayPhase.NIGHT, 0)).sumOf { it and COLOR_MASK })
      .isLessThan(pixels(null).sumOf { it and COLOR_MASK })
  }

  @Test
  fun `the city between day and dusk by the shader`() {
    assertThat(
        GoldenImage("day-light-shader").mismatch(drawn(LightMix(DayPhase.DAY, DayPhase.DUSK, 600)))
      )
      .isEmpty()
  }
}
