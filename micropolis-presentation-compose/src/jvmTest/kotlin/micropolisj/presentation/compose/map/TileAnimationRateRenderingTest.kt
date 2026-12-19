package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.foundation.map.TileConstants.FOUNTAIN
import micropolisj.gameplay.City
import micropolisj.presentation.client.map.TileAnimation
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val STEPS = 8

/** The large map draws the loops as often as its animation lets it hear of them. */
class TileAnimationRateRenderingTest {
  private val city = City(Random(1)).also { it.cityMap.setTile(1, 1, FOUNTAIN) }
  private val animation = TileAnimation()

  /** How often the map was drawn while the city animated [STEPS] times at the shown rate. */
  private fun drawsAt(ticks: Int): Int {
    animation.showEvery(ticks)
    val layer = layerOf(city)
    animation.gate(city.mapSource).events().subscribe(layer)
    val before = layer.tilesVersion

    repeat(STEPS) { city.simulation.step().animate() }

    return layer.tilesVersion - before
  }

  @Test
  fun `draws every frame at full rate`() {
    assertThat(drawsAt(1)).isEqualTo(STEPS)
  }

  @Test
  fun `draws a quarter as often at a quarter of the rate`() {
    assertThat(drawsAt(4)).isEqualTo(STEPS / 4)
  }
}
