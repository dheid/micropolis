package micropolisj.presentation.compose.map

import micropolisj.foundation.map.TileConstants.FOUNTAIN
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.map.MapMotion
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SHOWN_X = 20
private const val SHOWN_Y = 24
private const val BYTE_MASK = 0xff
private const val GREEN_MASK = 0xff00
private const val RED_SHIFT = 16

/** The tile shader reads which tile lies where from a picture of one pixel per tile. */
class TileNumbersTest {
  private val city = builtCity()
  private val layer = layerOf(city)

  @Test
  fun `the picture stays the same object while no tile changed`() {
    val first = layer.numbers()

    assertThat(layer.numbers()).isSameAs(first)
  }

  @Test
  fun `a changed tile makes another picture`() {
    val before = layer.numbers()

    city.cityMap.setTile(5, 5, FOUNTAIN)
    layer.tileChanged(5, 5)

    assertThat(layer.numbers()).isNotSameAs(before)
  }

  @Test
  fun `a pixel holds the number of the tile the layer shows there`() {
    val motion = MapMotion(StoppedTimer) {}
    motion.setReducedMotion(true)
    val frames = TileFrames.load()
    val shown = motion.shownTile(AnimatedTiles(city.mapSource.tiles()), SHOWN_X, SHOWN_Y)

    val color = layer.numbers().getColor(SHOWN_X, SHOWN_Y)

    assertThat((color shr RED_SHIFT and BYTE_MASK) or (color and GREEN_MASK))
      .isEqualTo(frames.tileNumber(shown))
  }

  @Test
  fun `the green byte holds the high byte of a number alone, in a loop too`() {
    city.cityMap.setTile(5, 5, 1028.toChar())
    city.cityMap.setTile(6, 5, FOUNTAIN)

    val numbers = layer.numbers()

    val above = numbers.getColor(5, 5)
    val looping = numbers.getColor(6, 5)
    assertThat(
        listOf(
          above shr RED_SHIFT and BYTE_MASK,
          above and GREEN_MASK shr 8,
          looping and GREEN_MASK shr 8,
        )
      )
      .containsExactly(4, 4, FOUNTAIN.code shr 8)
  }

  @Test
  fun `the blue byte of a river tile says open water`() {
    city.cityMap.setTile(5, 5, RIVER)

    assertThat(layer.numbers().getColor(5, 5) and BYTE_MASK).isEqualTo(1)
  }

  @Test
  fun `the blue byte of a road tile says no water`() {
    city.cityMap.setTile(5, 5, ROADS)

    assertThat(layer.numbers().getColor(5, 5) and BYTE_MASK).isEqualTo(0)
  }

  @Test
  fun `a changed tile reads no other place again`() {
    val before = layer.numbers().getColor(5, 5)

    city.cityMap.setTile(5, 5, FOUNTAIN)
    layer.redraw(SHOWN_X, SHOWN_Y)

    assertThat(layer.numbers().getColor(5, 5)).isEqualTo(before)
  }

  @Test
  fun `the next image of a loop makes no other picture`() {
    city.cityMap.setTile(5, 5, FOUNTAIN)
    val before = layer.numbers()

    layer.tilesAnimated()

    assertThat(layer.numbers()).isSameAs(before)
  }
}
