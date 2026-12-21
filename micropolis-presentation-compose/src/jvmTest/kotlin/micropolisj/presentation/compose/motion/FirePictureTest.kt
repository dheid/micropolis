package micropolisj.presentation.compose.motion

import micropolisj.foundation.map.TileConstants.FIRE
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileConstants.RUBBLE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SPOT = 5

/** The glow shader reads from a picture of one pixel per tile where a fire burns. */
class FirePictureTest {
  private val city = builtCity()
  private val layer = layerOf(city)

  private fun alphaAt(x: Int, y: Int): Int {
    val image = layer.fires.picture()
    val bytes = checkNotNull(image.peekPixels()).buffer.bytes
    return bytes[y * image.width + x].toInt() and 0xff
  }

  private fun burn(x: Int, y: Int) {
    city.cityMap.setTile(x, y, FIRE)
    layer.tileChanged(x, y)
  }

  @Test
  fun `has a pixel for every tile`() {
    assertThat(layer.fires.picture().width).isEqualTo(city.cityMap.width)
  }

  @Test
  fun `leaves every pixel clear in a city without fire`() {
    assertThat(layer.fires.burning).isZero()
  }

  @Test
  fun `sets the pixel of a tile that catches fire`() {
    burn(SPOT, SPOT)

    assertThat(alphaAt(SPOT, SPOT)).isEqualTo(255)
  }

  @Test
  fun `leaves the pixel beside a fire clear`() {
    burn(SPOT, SPOT)

    assertThat(alphaAt(SPOT + 1, SPOT)).isZero()
  }

  @Test
  fun `clears the pixel of a fire that is put out`() {
    burn(SPOT, SPOT)
    city.cityMap.setTile(SPOT, SPOT, RUBBLE)
    layer.tileChanged(SPOT, SPOT)

    assertThat(alphaAt(SPOT, SPOT)).isZero()
  }

  @Test
  fun `counts the fires`() {
    burn(SPOT, SPOT)
    burn(SPOT + 1, SPOT)

    assertThat(layer.fires.burning).isEqualTo(2)
  }

  @Test
  fun `counts a fire once however often its tile changes`() {
    burn(SPOT, SPOT)
    burn(SPOT, SPOT)

    assertThat(layer.fires.burning).isEqualTo(1)
  }

  @Test
  fun `stays the same picture while no fire starts or ends`() {
    val first = layer.fires.picture()

    city.cityMap.setTile(SPOT, SPOT, ROADS)
    layer.tileChanged(SPOT, SPOT)

    assertThat(layer.fires.picture()).isSameAs(first)
  }

  @Test
  fun `makes another picture when a fire starts`() {
    val first = layer.fires.picture()

    burn(SPOT, SPOT)

    assertThat(layer.fires.picture()).isNotSameAs(first)
  }

  @Test
  fun `counts the changes of the fires, so that a loop can follow them`() {
    val before = layer.fires.version

    burn(SPOT, SPOT)

    assertThat(layer.fires.version).isGreaterThan(before)
  }

  @Test
  fun `reads every tile anew when the whole map changes`() {
    city.cityMap.setTile(SPOT, SPOT, FIRE)
    layer.wholeMapChanged()

    assertThat(layer.fires.burning).isEqualTo(1)
  }
}
