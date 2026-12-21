package micropolisj.presentation.compose.light

import java.awt.image.BufferedImage
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.NUCLEAR
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.foundation.map.TileConstants.ROADS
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
private const val WATER_COLUMN = 11
private const val WATER_ROW = 11
private const val GREEN = 8
private const val ALL_BITS = 0xff

/** The contact shadows as the shader draws them; Skia runs it without a GPU too. */
class ContactShadeRenderingTest {
  private val city = builtCity()

  /** Open land with a tall building, a road right of it and a pond at the lower right. */
  private fun built(): MapLayer {
    for (y in OPEN_LAND_FROM..OPEN_LAND_TO) {
      for (x in OPEN_LAND_FROM..OPEN_LAND_TO) {
        city.cityMap.setTile(x, y, DIRT)
      }
    }
    city.cityMap.setTile(BUILDING_COLUMN, BUILDING_ROW, NUCLEAR)
    city.cityMap.setTile(BUILDING_COLUMN + 1, BUILDING_ROW, ROADS)
    for (y in WATER_ROW - 1..WATER_ROW + 1) {
      for (x in WATER_COLUMN - 1..WATER_COLUMN + 1) {
        city.cityMap.setTile(x, y, RIVER)
      }
    }
    return layerOf(city)
  }

  private fun view(
    layer: MapLayer,
    contact: Boolean,
    shadows: Boolean = false,
    shadowLevel: Float = 1f,
  ): BufferedImage =
    rendered(
      sceneOf(
        layer,
        sprites = emptyArray(),
        contactShadows = contact,
        buildingShadows = shadows,
        shadowLevel = shadowLevel,
      ),
      VIEW,
      VIEW,
    )

  /**
   * The pixel [right] and [down] sixteenths of a tile from the upper left of tile [column], [row].
   */
  private fun at(column: Int, row: Int, right: Int, down: Int): Pair<Int, Int> =
    (column * TILE + TILE * right / 16) to (row * TILE + TILE * down / 16)

  private fun green(image: BufferedImage, at: Pair<Int, Int>): Int =
    image.getRGB(at.first, at.second) shr GREEN and ALL_BITS

  private fun darkening(on: BufferedImage, off: BufferedImage, at: Pair<Int, Int>): Int =
    green(off, at) - green(on, at)

  private val besideBuilding = at(BUILDING_COLUMN + 1, BUILDING_ROW, 1, 8)
  private val middleOfRoad = at(BUILDING_COLUMN + 1, BUILDING_ROW, 8, 8)
  private val onBuilding = at(BUILDING_COLUMN, BUILDING_ROW, 8, 8)
  private val farAway = at(OPEN_LAND_FROM, OPEN_LAND_FROM, 8, 8)
  private val besideWater = at(WATER_COLUMN - 2, WATER_ROW, 15, 8)
  private val inWater = at(WATER_COLUMN, WATER_ROW, 8, 8)

  @Test
  fun `darkens the road right next to a tall building`() {
    val layer = built()

    assertThat(darkening(view(layer, true), view(layer, false), besideBuilding)).isPositive()
  }

  @Test
  fun `leaves the middle of that road as it is`() {
    val layer = built()

    assertThat(view(layer, true).getRGB(middleOfRoad.first, middleOfRoad.second))
      .isEqualTo(view(layer, false).getRGB(middleOfRoad.first, middleOfRoad.second))
  }

  @Test
  fun `leaves a pixel on the building as it is`() {
    val layer = built()

    assertThat(view(layer, true).getRGB(onBuilding.first, onBuilding.second))
      .isEqualTo(view(layer, false).getRGB(onBuilding.first, onBuilding.second))
  }

  @Test
  fun `leaves open land far from anything as it is`() {
    val layer = built()

    assertThat(view(layer, true).getRGB(farAway.first, farAway.second))
      .isEqualTo(view(layer, false).getRGB(farAway.first, farAway.second))
  }

  @Test
  fun `darkens the land at the edge of the water`() {
    val layer = built()

    assertThat(darkening(view(layer, true), view(layer, false), besideWater)).isPositive()
  }

  @Test
  fun `shades the edge of the water less than the foot of a building`() {
    val layer = built()
    val on = view(layer, true)
    val off = view(layer, false)

    assertThat(darkening(on, off, besideWater)).isLessThan(darkening(on, off, besideBuilding))
  }

  @Test
  fun `leaves the open water as it is`() {
    val layer = built()

    assertThat(view(layer, true).getRGB(inWater.first, inWater.second))
      .isEqualTo(view(layer, false).getRGB(inWater.first, inWater.second))
  }

  @Test
  fun `lightens no pixel`() {
    val layer = built()
    val on = view(layer, true).getRGB(0, 0, VIEW, VIEW, null, 0, VIEW)
    val off = view(layer, false).getRGB(0, 0, VIEW, VIEW, null, 0, VIEW)

    assertThat(on.sumOf { it shr GREEN and ALL_BITS })
      .isLessThan(off.sumOf { it shr GREEN and ALL_BITS })
  }

  @Test
  fun `darkens a pixel by no more than the greater of the two shades where both are drawn`() {
    val layer = built()
    val off = view(layer, false)
    val contact = darkening(view(layer, true), off, besideBuilding)
    val shadow = darkening(view(layer, false, shadows = true), off, besideBuilding)

    assertThat(darkening(view(layer, true, shadows = true), off, besideBuilding))
      .isLessThanOrEqualTo(maxOf(contact, shadow) + 1)
  }

  @Test
  fun `still darkens by night when the building shadows are gone`() {
    val layer = built()

    assertThat(darkening(view(layer, true, true, 0f), view(layer, false), besideBuilding))
      .isPositive()
  }

  @Test
  fun `takes the shade away when the building is bulldozed`() {
    val layer = built()
    city.cityMap.setTile(BUILDING_COLUMN, BUILDING_ROW, DIRT)
    layer.tileChanged(BUILDING_COLUMN, BUILDING_ROW)

    assertThat(view(layer, true).getRGB(besideBuilding.first, besideBuilding.second))
      .isEqualTo(view(layer, false).getRGB(besideBuilding.first, besideBuilding.second))
  }
}
