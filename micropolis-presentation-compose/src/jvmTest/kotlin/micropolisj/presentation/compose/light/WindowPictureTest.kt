package micropolisj.presentation.compose.light

import micropolisj.foundation.map.TileConstants.CZB
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.gameplay.City
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val CENTER_X = 10
private const val CENTER_Y = 10
private const val ARRIVAL = 5_000L
private const val DARK = 255

/** The picture that tells the tile shader which windows are dark: one pixel per tile. */
class WindowPictureTest {
  private val city: City = builtCity()
  private var now = 0L

  /** Builds a commercial zone around the center, without power, before a layer reads the city. */
  private fun zone() {
    for (row in 0 until 3) {
      for (column in 0 until 3) {
        city.cityMap.setTile(
          CENTER_X - 1 + column,
          CENTER_Y - 1 + row,
          (CZB - 4 + row * 3 + column),
        )
      }
    }
  }

  private fun layer(reducedMotion: Boolean = true): MapLayer =
    layerOf(city, nowMillis = { now }, reducedMotion = reducedMotion)

  private fun darknessAt(layer: MapLayer, x: Int, y: Int): Int =
    checkNotNull(layer.windows.picture().peekPixels())
      .buffer
      .bytes[y * layer.windows.width + x]
      .toInt() and 0xff

  private fun corner(layer: MapLayer): Int = darknessAt(layer, CENTER_X - 1, CENTER_Y - 1)

  /** A layer that saw the zone without power, with the power arriving at [ARRIVAL]. */
  private fun layerWherePowerArrives(reducedMotion: Boolean): MapLayer {
    zone()
    val layer = layer(reducedMotion)
    now = ARRIVAL
    city.cityMap.setTilePower(CENTER_X, CENTER_Y, true)
    layer.windows.markAll()
    return layer
  }

  @Test
  fun `darkens the windows of a zone without power`() {
    zone()

    assertThat(corner(layer())).isEqualTo(DARK)
  }

  @Test
  fun `leaves the windows of a zone with power lit`() {
    zone()
    city.cityMap.setTilePower(CENTER_X, CENTER_Y, true)

    assertThat(corner(layer())).isZero()
  }

  @Test
  fun `takes the power of the whole zone from its center`() {
    zone()
    city.cityMap.setTilePower(CENTER_X, CENTER_Y, true)

    assertThat(darknessAt(layer(), CENTER_X + 1, CENTER_Y + 1)).isZero()
  }

  @Test
  fun `leaves a road alone`() {
    city.cityMap.setTile(3, 3, ROADS)

    assertThat(darknessAt(layer(), 3, 3)).isZero()
  }

  @Test
  fun `lights the windows at once with reduced motion`() {
    val layer = layerWherePowerArrives(reducedMotion = true)

    assertThat(corner(layer)).isZero()
  }

  @Test
  fun `lights the windows when power arrives`() {
    val layer = layerWherePowerArrives(reducedMotion = false)

    assertThat(corner(layer)).isZero()
  }

  @Test
  fun `blinks the windows out a hundred milliseconds after power arrives`() {
    val layer = layerWherePowerArrives(reducedMotion = false)
    now = ARRIVAL + 100
    layer.windows.advance()

    assertThat(corner(layer)).isEqualTo(DARK)
  }

  @Test
  fun `lights the windows again three hundred milliseconds after power arrives`() {
    val layer = layerWherePowerArrives(reducedMotion = false)
    now = ARRIVAL + 100
    layer.windows.advance()
    now = ARRIVAL + 300
    layer.windows.advance()

    assertThat(corner(layer)).isZero()
  }

  @Test
  fun `keeps asking for frames while the windows blink`() {
    val layer = layerWherePowerArrives(reducedMotion = false)
    now = ARRIVAL + 100

    assertThat(layer.windows.advance()).isTrue()
  }

  @Test
  fun `asks for no frame once the blink is over`() {
    val layer = layerWherePowerArrives(reducedMotion = false)
    now = ARRIVAL + 500

    assertThat(layer.windows.advance()).isFalse()
  }

  @Test
  fun `leaves the windows lit after the blink`() {
    val layer = layerWherePowerArrives(reducedMotion = false)
    now = ARRIVAL + 100
    layer.windows.advance()
    now = ARRIVAL + 500
    layer.windows.advance()

    assertThat(corner(layer)).isZero()
  }

  @Test
  fun `settling lights the windows that blink`() {
    val layer = layerWherePowerArrives(reducedMotion = false)
    now = ARRIVAL + 100
    layer.windows.advance()
    layer.windows.settle()

    assertThat(corner(layer)).isZero()
  }

  @Test
  fun `starts no blink for a city that was just loaded`() {
    zone()
    city.cityMap.setTilePower(CENTER_X, CENTER_Y, true)
    val layer = layer(reducedMotion = false)
    layer.wholeMapChanged()

    assertThat(layer.windows.advance()).isFalse()
  }

  @Test
  fun `makes another picture when a window changes`() {
    zone()
    val layer = layer()
    val first = layer.windows.picture()
    city.cityMap.setTilePower(CENTER_X, CENTER_Y, true)
    layer.windows.markAll()

    assertThat(layer.windows.picture()).isNotSameAs(first)
  }
}
