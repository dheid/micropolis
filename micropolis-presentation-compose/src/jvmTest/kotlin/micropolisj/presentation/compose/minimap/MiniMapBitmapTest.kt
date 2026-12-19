package micropolisj.presentation.compose.minimap

import micropolisj.foundation.map.MapState
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.view.ZoneFilter
import micropolisj.presentation.client.map.AnimatedTiles
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The small map says whether a drawing changed a pixel, so that only then it makes a picture. */
class MiniMapBitmapTest {
  private val city = goldenMap()
  private val tiles = AnimatedTiles(city.tiles())
  private val map =
    MiniMapBitmap(city, tiles, MiniMapTileImages(TileFrames.load()), ZoneFilter.open())

  @Test
  fun `a whole map drawn first changes pixels`() {
    assertThat(map.draw(MapState.ALL)).isTrue()
  }

  @Test
  fun `a whole map drawn again changes nothing`() {
    map.draw(MapState.ALL)

    assertThat(map.draw(MapState.ALL)).isFalse()
  }

  @Test
  fun `a tile drawn again changes nothing`() {
    map.draw(MapState.ALL)

    assertThat(map.draw(MapState.ALL, 3, 2)).isFalse()
  }

  @Test
  fun `loops drawn again in the same frame change nothing`() {
    map.draw(MapState.ALL)

    assertThat(map.drawLoops(MapState.ALL)).isFalse()
  }

  @Test
  fun `the next frame of a loop changes pixels`() {
    map.draw(MapState.ALL)
    tiles.showNextFrame()

    assertThat(map.drawLoops(MapState.ALL)).isTrue()
  }

  @Test
  fun `another map state changes pixels`() {
    map.draw(MapState.ALL)

    assertThat(map.draw(MapState.RESIDENTIAL)).isTrue()
  }
}
