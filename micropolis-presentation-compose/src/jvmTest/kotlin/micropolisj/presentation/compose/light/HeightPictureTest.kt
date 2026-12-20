package micropolisj.presentation.compose.light

import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.NUCLEAR
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileConstants.WOODS
import micropolisj.presentation.client.maplook.light.TileHeights
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SPOT = 5

/** The shadow shader reads from a picture of one pixel per tile with the height of the tile. */
class HeightPictureTest {
  private val city = builtCity()

  // a spot of open land, so that the tests do not depend on what the city built there
  private fun layerWithBareSpot(): MapLayer {
    city.cityMap.setTile(SPOT, SPOT, DIRT)
    return layerOf(city)
  }

  private fun heightAt(layer: MapLayer, x: Int, y: Int): Int {
    val image = layer.heights.picture()
    val bytes = checkNotNull(image.peekPixels()).buffer.bytes
    return bytes[y * image.width + x].toInt() and 0xff
  }

  private fun build(layer: MapLayer, x: Int, y: Int, tile: Char) {
    city.cityMap.setTile(x, y, tile)
    layer.tileChanged(x, y)
  }

  @Test
  fun `has a pixel for every tile`() {
    assertThat(layerWithBareSpot().heights.picture().width).isEqualTo(city.cityMap.width)
  }

  @Test
  fun `leaves the pixel of open land at the ground`() {
    assertThat(heightAt(layerWithBareSpot(), SPOT, SPOT)).isZero()
  }

  @Test
  fun `raises the pixel of a tile to the height of the tile`() {
    val layer = layerWithBareSpot()

    build(layer, SPOT, SPOT, NUCLEAR)

    assertThat(heightAt(layer, SPOT, SPOT)).isEqualTo(TileHeights.heightOf(NUCLEAR.code))
  }

  @Test
  fun `leaves the pixel beside a raised tile at the ground`() {
    val layer = layerWithBareSpot()

    build(layer, SPOT, SPOT, NUCLEAR)

    assertThat(heightAt(layer, SPOT + 1, SPOT + 1)).isZero()
  }

  @Test
  fun `lowers the pixel of a tile that is bulldozed`() {
    val layer = layerWithBareSpot()
    build(layer, SPOT, SPOT, NUCLEAR)

    build(layer, SPOT, SPOT, DIRT)

    assertThat(heightAt(layer, SPOT, SPOT)).isZero()
  }

  @Test
  fun `counts the raised tiles`() {
    val layer = layerWithBareSpot()
    val before = layer.heights.raised

    build(layer, SPOT, SPOT, WOODS)
    build(layer, SPOT + 1, SPOT, WOODS)

    assertThat(layer.heights.raised).isEqualTo(before + 2)
  }

  @Test
  fun `counts a raised tile once however often its tile changes`() {
    val layer = layerWithBareSpot()
    val before = layer.heights.raised

    build(layer, SPOT, SPOT, WOODS)
    build(layer, SPOT, SPOT, NUCLEAR)

    assertThat(layer.heights.raised).isEqualTo(before + 1)
  }

  @Test
  fun `stops counting a tile that is bulldozed`() {
    val layer = layerWithBareSpot()
    val before = layer.heights.raised
    build(layer, SPOT, SPOT, WOODS)

    build(layer, SPOT, SPOT, DIRT)

    assertThat(layer.heights.raised).isEqualTo(before)
  }

  @Test
  fun `stays the same picture while no height changes`() {
    val layer = layerWithBareSpot()
    val first = layer.heights.picture()

    build(layer, SPOT, SPOT, ROADS)

    assertThat(layer.heights.picture()).isSameAs(first)
  }

  @Test
  fun `makes another picture when a height changes`() {
    val layer = layerWithBareSpot()
    val first = layer.heights.picture()

    build(layer, SPOT, SPOT, WOODS)

    assertThat(layer.heights.picture()).isNotSameAs(first)
  }

  @Test
  fun `reads every tile anew when the whole map changes`() {
    val layer = layerWithBareSpot()
    city.cityMap.setTile(SPOT, SPOT, NUCLEAR)

    layer.wholeMapChanged()

    assertThat(heightAt(layer, SPOT, SPOT)).isEqualTo(TileHeights.heightOf(NUCLEAR.code))
  }
}
