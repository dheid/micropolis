package micropolisj.presentation.compose.roadsign

import java.awt.image.BufferedImage
import micropolisj.foundation.map.CityLocation
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 40 * TILE
private const val SIGN_X = 5
private const val SIGN_Y = 6
private const val LEFT = SIGN_X * TILE
private const val TOP = SIGN_Y * TILE

/** A zone without a road carries a round sign with a crossed out road on its center tile. */
class RoadSignDrawingTest {
  private val layer = layerOf(builtCity())

  private fun drawn(zones: List<CityLocation>): BufferedImage =
    rendered(sceneOf(layer, roadlessZones = zones), VIEW, VIEW)

  private val signed = drawn(listOf(CityLocation(SIGN_X, SIGN_Y)))

  private fun brightest(rgb: Int): Int =
    maxOf(rgb shr 16 and 0xFF, rgb shr 8 and 0xFF, rgb and 0xFF)

  @Test
  fun `changes the tile of the zone and no other`() {
    val plain = drawn(listOf())
    val changed =
      (0 until VIEW * VIEW)
        .filter { plain.getRGB(it % VIEW, it / VIEW) != signed.getRGB(it % VIEW, it / VIEW) }
        .map { CityLocation(it % VIEW / TILE, it / VIEW / TILE) }
        .toSet()

    assertThat(changed).containsExactly(CityLocation(SIGN_X, SIGN_Y))
  }

  @Test
  fun `has a dark outline at the top`() {
    assertThat(brightest(signed.getRGB(LEFT + TILE / 2, TOP))).isLessThan(0x50)
  }

  @Test
  fun `has a white disc beside the road`() {
    assertThat(signed.getRGB(LEFT + 3, TOP + TILE / 2)).isEqualTo(0xFFFFFFFF.toInt())
  }

  @Test
  fun `crosses the road out with a red bar`() {
    assertThat(signed.getRGB(LEFT + TILE / 2, TOP + TILE / 2)).isEqualTo(0xFFD32F2F.toInt())
  }
}
