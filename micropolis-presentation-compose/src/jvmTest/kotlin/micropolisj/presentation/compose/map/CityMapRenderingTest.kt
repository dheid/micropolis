package micropolisj.presentation.compose.map

import java.awt.image.BufferedImage
import micropolisj.foundation.map.CityLocation
import micropolisj.presentation.client.map.CursorArea
import micropolisj.presentation.client.map.ToolCursorColors
import micropolisj.presentation.client.map.ToolMark
import micropolisj.testing.GoldenImage
import micropolisj.testing.OtherThread
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val COLUMNS = 40
private const val ROWS = 32
private const val WIDTH = COLUMNS * TILE
private const val HEIGHT = ROWS * TILE
private const val GREEN = 0xFF00FF00.toInt()
private const val WHITE = 0xFFFFFFFF.toInt()

/** The large map must look as the classic map did. */
class CityMapRenderingTest {
  private lateinit var layer: MapLayer

  // the map follows the city from the start, as in the game, so that its smoke is as far as it was
  // in the classic pictures
  private val city = builtCity {
    layer = layerOf(it)
    it.mapSource.events().subscribe(layer)
  }

  init {
    // the blinking bolt draws a zone again that got power, but its timer never fires here
    layer.drawAll()
  }

  private fun mark(blocked: Set<CityLocation> = setOf()) =
    ToolMark(CursorArea(5, 10, 3, 3), ToolCursorColors(GREEN, 0x6000FF00), blocked, emptySet())

  @Test
  fun drawsTheTilesAndSpritesAsTheClassicMapDid() {
    val drawn = drawn(layer, WIDTH, HEIGHT)

    assertThat(GoldenImage("city-map").mismatch(drawn)).isEmpty()
  }

  @Test
  fun framesTheTilesOfTheToolInItsColor() {
    val drawn = drawn(layer, WIDTH, HEIGHT, mark())

    assertThat(drawn.getRGB(5 * TILE - 3, 10 * TILE + TILE)).isEqualTo(GREEN)
  }

  @Test
  fun crossesOutTheTilesTheToolCannotBuildOn() {
    val drawn = drawn(layer, WIDTH, HEIGHT, mark(setOf(CityLocation(6, 11))))

    assertThat(drawn.getRGB(6 * TILE + TILE / 2 - 1, 11 * TILE + TILE / 2 - 1)).isEqualTo(WHITE)
  }

  @Test
  fun drawsTheSameOnAnotherThread() {
    val here = pixels(drawn(layer, WIDTH, HEIGHT))

    assertThat(OtherThread.call { pixels(drawn(layer, WIDTH, HEIGHT)) }).isEqualTo(here)
  }

  private fun pixels(image: BufferedImage): IntArray =
    image.getRGB(0, 0, WIDTH, HEIGHT, null, 0, WIDTH)

  @Test
  fun drawsAChangedTileAgain() {
    city.cityMap.setTile(1, 1, 0.toChar())

    assertThat(GoldenImage("city-map-changed").mismatch(drawn(layer, WIDTH, HEIGHT))).isEmpty()
  }

  @Test
  fun drawsTheSpritesAsTheClassicMapDid() {
    city.disasters.monster()
    city.disasters.tornado()

    val drawn = drawn(layer, WIDTH * 3, HEIGHT * 3)

    assertThat(GoldenImage("city-map-sprites").mismatch(drawn)).isEmpty()
  }

  @Test
  fun countsTheMovesOfTheSprites() {
    city.disasters.tornado()
    val layer = layerOf(city)

    layer.spriteMoved(city.mapSource.sprites().get().first())

    assertThat(layer.spritesVersion).isEqualTo(1)
  }
}
