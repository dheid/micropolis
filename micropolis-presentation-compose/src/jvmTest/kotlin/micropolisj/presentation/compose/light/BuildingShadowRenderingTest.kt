package micropolisj.presentation.compose.light

import java.awt.image.BufferedImage
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.HOUSE
import micropolisj.foundation.map.TileConstants.NUCLEAR
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.presentation.client.maplook.light.BuildingShadow
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400
private const val BUILDING_COLUMN = 6
private const val BUILDING_ROW = 6
private const val OPEN_LAND_FROM = 3
private const val OPEN_LAND_TO = 14
private const val GREEN = 8

/** The shadows as the shader draws them; Skia runs it without a GPU too. */
class BuildingShadowRenderingTest {
  private val city = builtCity()

  /** Open land, with [tile] standing at the building and a road at its lower right. */
  private fun built(tile: Char = NUCLEAR): MapLayer {
    for (y in OPEN_LAND_FROM..OPEN_LAND_TO) {
      for (x in OPEN_LAND_FROM..OPEN_LAND_TO) {
        city.cityMap.setTile(x, y, DIRT)
      }
    }
    city.cityMap.setTile(BUILDING_COLUMN, BUILDING_ROW, tile)
    city.cityMap.setTile(BUILDING_COLUMN + 1, BUILDING_ROW + 1, ROADS)
    return layerOf(city)
  }

  private fun view(layer: MapLayer, shadowed: Boolean, level: Float = 1f): BufferedImage =
    rendered(
      sceneOf(layer, sprites = emptyArray(), buildingShadows = shadowed, shadowLevel = level),
      VIEW,
      VIEW,
    )

  /** The middle of the tile [right] columns right of and [down] rows below the building. */
  private fun beside(right: Int, down: Int): Pair<Int, Int> =
    ((BUILDING_COLUMN + right) * TILE + TILE / 2) to ((BUILDING_ROW + down) * TILE + TILE / 2)

  private fun green(image: BufferedImage, at: Pair<Int, Int>): Int =
    image.getRGB(at.first, at.second) shr GREEN and 0xff

  private fun darkening(on: BufferedImage, off: BufferedImage, at: Pair<Int, Int>): Int =
    green(off, at) - green(on, at)

  @Test
  fun `darkens the road at the lower right of a tall building`() {
    val layer = built()

    assertThat(darkening(view(layer, true), view(layer, false), beside(1, 1))).isPositive()
  }

  @Test
  fun `leaves the land at the upper left of a tall building as it is`() {
    val layer = built()
    val at = beside(-1, -1)

    assertThat(view(layer, true).getRGB(at.first, at.second))
      .isEqualTo(view(layer, false).getRGB(at.first, at.second))
  }

  @Test
  fun `leaves open land far from any building as it is`() {
    val layer = built()
    val at = beside(5, 5)

    assertThat(view(layer, true).getRGB(at.first, at.second))
      .isEqualTo(view(layer, false).getRGB(at.first, at.second))
  }

  @Test
  fun `leaves the building itself as it is`() {
    val layer = built()
    val at = beside(0, 0)

    assertThat(view(layer, true).getRGB(at.first, at.second))
      .isEqualTo(view(layer, false).getRGB(at.first, at.second))
  }

  @Test
  fun `throws the shadow of a house shorter than the one of a nuclear power plant`() {
    val tall = built()
    val tallDarkening = darkening(view(tall, true), view(tall, false), beside(1, 1))
    val low = built(HOUSE)

    assertThat(darkening(view(low, true), view(low, false), beside(1, 1))).isLessThan(tallDarkening)
  }

  @Test
  fun `fades the shadow with the distance from the building`() {
    val layer = built()
    val on = view(layer, true)
    val off = view(layer, false)

    assertThat(darkening(on, off, beside(2, 2))).isLessThan(darkening(on, off, beside(1, 1)))
  }

  @Test
  fun `darkens a pixel by no more than the greatest shade`() {
    val layer = built()
    val at = beside(1, 1)
    val floor = green(view(layer, false), at) * (1f - BuildingShadow.MAX_SHADE)

    assertThat(green(view(layer, true), at).toFloat()).isGreaterThanOrEqualTo(floor - 1f)
  }

  @Test
  fun `casts a weaker shadow where the sun is low`() {
    val layer = built()
    val off = view(layer, false)

    assertThat(darkening(view(layer, true, 0.5f), off, beside(1, 1)))
      .isLessThan(darkening(view(layer, true, 1f), off, beside(1, 1)))
  }

  @Test
  fun `casts no shadow at night`() {
    val layer = built()
    val at = beside(1, 1)

    assertThat(view(layer, true, 0f).getRGB(at.first, at.second))
      .isEqualTo(view(layer, false).getRGB(at.first, at.second))
  }

  @Test
  fun `takes the shadow away when the building is bulldozed`() {
    val layer = built()
    city.cityMap.setTile(BUILDING_COLUMN, BUILDING_ROW, DIRT)
    layer.tileChanged(BUILDING_COLUMN, BUILDING_ROW)
    val at = beside(1, 1)

    assertThat(view(layer, true).getRGB(at.first, at.second))
      .isEqualTo(view(layer, false).getRGB(at.first, at.second))
  }

  @Test
  fun `draws the same picture twice`() {
    val layer = built()
    val at = beside(1, 1)

    assertThat(view(layer, true).getRGB(at.first, at.second))
      .isEqualTo(view(layer, true).getRGB(at.first, at.second))
  }
}
