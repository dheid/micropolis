package micropolisj.presentation.compose.minimap

import androidx.compose.ui.graphics.toPixelMap
import micropolisj.foundation.map.MapState
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.view.ZoneFilter
import micropolisj.presentation.client.map.AnimatedTiles
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The picture of the small map is the same however its pixels came about. */
class MiniMapBitmapPictureTest {
  private val city = goldenMap()
  private val tiles = AnimatedTiles(city.tiles())
  private val images = MiniMapTileImages(TileFrames.load())
  private val map = MiniMapBitmap(city, tiles, images, ZoneFilter.open())

  @Test
  fun `a picture kept up to date equals a picture drawn anew`() {
    map.draw(MapState.ALL)
    tiles.showNextFrame()
    map.drawLoops(MapState.ALL)
    val anew = MiniMapBitmap(city, tiles, images, ZoneFilter.open())
    anew.draw(MapState.ALL)

    assertThat(pixelsOf(map)).isEqualTo(pixelsOf(anew))
  }

  @Test
  fun `the same after another map state`() {
    map.draw(MapState.ALL)
    map.draw(MapState.RESIDENTIAL)
    val anew = MiniMapBitmap(city, tiles, images, ZoneFilter.open())
    anew.draw(MapState.RESIDENTIAL)

    assertThat(pixelsOf(map)).isEqualTo(pixelsOf(anew))
  }

  @Test
  fun `a picture made earlier keeps its pixels`() {
    map.draw(MapState.ALL)
    val earlier = map.image()
    val copy = earlier.toPixelMap().buffer.copyOf()
    tiles.showNextFrame()
    map.drawLoops(MapState.ALL)

    assertThat(earlier.toPixelMap().buffer).isEqualTo(copy)
  }

  @Test
  fun `the picture is made once`() {
    map.draw(MapState.ALL)

    assertThat(map.image()).isSameAs(map.image())
  }

  private fun pixelsOf(bitmap: MiniMapBitmap): IntArray = bitmap.image().toPixelMap().buffer
}
