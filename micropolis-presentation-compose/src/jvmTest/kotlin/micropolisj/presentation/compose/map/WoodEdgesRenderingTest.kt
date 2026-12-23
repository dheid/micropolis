package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileConstants.WOODS
import micropolisj.foundation.map.TileConstants.WOOD_ENDS
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.compose.TileSheets
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val CUT_X = 20
private const val CUT_Y = 20
private const val WOOD_NUMBER = 37
private const val EDGE_TO_THE_EAST = 27
private const val BYTE_MASK = 0xff
private const val GREEN_MASK = 0xff00
private const val RED_SHIFT = 16

/** A wood that something cuts ends beside the cut, as soon as the city tells of the change. */
class WoodEdgesRenderingTest {
  private val city = City(Random(7))
  private val sheets = TileSheets(GraphicsSet.modern())

  init {
    for (y in 10 until 30) {
      for (x in 10 until 30) {
        city.cityMap.setTile(x, y, WOODS)
      }
    }
  }

  private fun MapLayer.place(x: Int, y: Int, tile: Char) {
    this@WoodEdgesRenderingTest.city.cityMap.setTile(x, y, tile)
    tileChanged(x, y)
  }

  /** The number the tile shader reads at the place. */
  private fun MapLayer.numberAt(x: Int, y: Int): Int {
    val color = numbers().getColor(x, y)
    return (color shr RED_SHIFT and BYTE_MASK) or (color and GREEN_MASK)
  }

  /** The pixels of the tile at the place in the picture that is shown without a GPU. */
  private fun MapLayer.pixelsAt(x: Int, y: Int): IntArray {
    drawEveryChunk()
    val pixels = IntArray(pictureTile * pictureTile)
    image.readPixels(pixels, x * pictureTile, y * pictureTile, pictureTile, pictureTile)
    return pixels
  }

  @Test
  fun `the wood beside a new road shows its edge at once`() {
    val layer = layerOf(city, sheets = sheets)
    layer.numbers()

    layer.place(CUT_X, CUT_Y, ROADS)

    assertThat(layer.numberAt(CUT_X + 1, CUT_Y)).isEqualTo(EDGE_TO_THE_EAST)
  }

  @Test
  fun `the wood grows together again when the road is undone`() {
    val layer = layerOf(city, sheets = sheets)
    layer.place(CUT_X, CUT_Y, ROADS)
    layer.numbers()

    layer.place(CUT_X, CUT_Y, WOODS)

    assertThat(layer.numberAt(CUT_X + 1, CUT_Y)).isEqualTo(WOOD_NUMBER)
  }

  @Test
  fun `the last tile of a bulldozed wood stands alone`() {
    val layer = layerOf(city, sheets = sheets)
    layer.numbers()

    for ((x, y) in listOf(19 to 20, 21 to 20, 20 to 19, 20 to 21)) {
      layer.place(x, y, DIRT)
    }

    assertThat(layer.numberAt(CUT_X, CUT_Y)).isEqualTo(WOOD_ENDS.code)
  }

  @Test
  fun `the wood beside a new road is drawn anew without a GPU too`() {
    val layer = layerOf(city, sheets = sheets)
    val before = layer.pixelsAt(CUT_X, CUT_Y + 1)

    layer.place(CUT_X, CUT_Y, ROADS)

    assertThat(layer.pixelsAt(CUT_X, CUT_Y + 1)).isNotEqualTo(before)
  }

  @Test
  fun `the classic pictures keep the wood cut as the original`() {
    val layer = layerOf(city)
    layer.numbers()

    layer.place(CUT_X, CUT_Y, ROADS)

    assertThat(layer.numberAt(CUT_X + 1, CUT_Y)).isEqualTo(WOOD_NUMBER)
  }
}
