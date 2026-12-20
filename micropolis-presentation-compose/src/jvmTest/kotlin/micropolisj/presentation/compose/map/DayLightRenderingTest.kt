package micropolisj.presentation.compose.map

import androidx.compose.ui.unit.IntOffset
import java.awt.image.BufferedImage
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 17 * TILE
private const val HEIGHT = 7 * TILE
private const val MIDDLE_OF_DAWN = 0.05f
private const val MIDDLE_OF_DUSK = 0.55f

/**
 * The power plant and the zone of [builtCity] by day on the left and in the light of the time on
 * the right.
 */
class DayLightRenderingTest {
  private val city = builtCity()

  private fun piece(tint: TileTint): BufferedImage {
    val origin = IntOffset(17 * TILE, 22 * TILE)
    val scene = sceneOf(layerOf(city, tint), origin = origin, sprites = emptyArray())
    return rendered(scene, WIDTH, HEIGHT)
  }

  private fun dayAnd(partOfDay: Float): BufferedImage {
    val both = BufferedImage(2 * WIDTH + TILE, HEIGHT, BufferedImage.TYPE_INT_ARGB)
    val graphics = both.createGraphics()
    graphics.drawImage(piece(TileTints.none()), 0, 0, null)
    graphics.drawImage(piece(TileTints.dayLight(partOfDay)), WIDTH + TILE, 0, null)
    graphics.dispose()
    return both
  }

  @Test
  fun `the city at dusk is lit red`() {
    assertThat(GoldenImage("day-light-dusk").mismatch(dayAnd(MIDDLE_OF_DUSK))).isEmpty()
  }

  @Test
  fun `the city at dawn is lit cool`() {
    assertThat(GoldenImage("day-light-dawn").mismatch(dayAnd(MIDDLE_OF_DAWN))).isEmpty()
  }
}
