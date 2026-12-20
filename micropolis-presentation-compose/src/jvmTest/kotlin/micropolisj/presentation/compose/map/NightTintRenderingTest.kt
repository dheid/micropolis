package micropolisj.presentation.compose.map

import androidx.compose.ui.unit.IntOffset
import java.awt.image.BufferedImage
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 17 * TILE
private const val HEIGHT = 7 * TILE

/** The power plant and the zone of [builtCity] by day on the left and by night on the right. */
class NightTintRenderingTest {
  private val city = builtCity()

  private fun piece(tint: TileTint): BufferedImage {
    val origin = IntOffset(17 * TILE, 22 * TILE)
    val scene = sceneOf(layerOf(city, tint), origin = origin, sprites = emptyArray())
    return rendered(scene, WIDTH, HEIGHT)
  }

  private fun dayAndNight(): BufferedImage {
    val both = BufferedImage(2 * WIDTH + TILE, HEIGHT, BufferedImage.TYPE_INT_ARGB)
    val graphics = both.createGraphics()
    graphics.drawImage(piece(TileTints.none()), 0, 0, null)
    graphics.drawImage(piece(NightTint.night()), WIDTH + TILE, 0, null)
    graphics.dispose()
    return both
  }

  @Test
  fun `the city at night is dark and its windows stay lit`() {
    assertThat(GoldenImage("night-tint").mismatch(dayAndNight())).isEmpty()
  }
}
