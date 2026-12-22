package micropolisj.presentation.compose.map

import java.awt.image.BufferedImage
import micropolisj.foundation.map.CityLocation
import micropolisj.gameplay.tool.SiteNeed
import micropolisj.presentation.client.map.CursorArea
import micropolisj.presentation.client.map.ToolCursorColors
import micropolisj.presentation.client.map.ToolMark
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val COLUMNS = 40
private const val ROWS = 32
private const val LEFT = 5
private const val TOP = 10

/** The signs inside the frame of a zone tool that tell what a zone would lack there. */
class SiteSignRenderingTest {
  private val layer: MapLayer = layerOf(builtCity()).also { it.drawAll() }

  private fun view(vararg missing: SiteNeed): BufferedImage =
    drawn(
      layer,
      COLUMNS * TILE,
      ROWS * TILE,
      ToolMark(
        CursorArea(LEFT, TOP, 3, 3),
        ToolCursorColors(0xFF00FF00.toInt(), 0x6000FF00),
        emptySet(),
        missing.toSet(),
      ),
    )

  private fun changedTiles(vararg missing: SiteNeed): Set<CityLocation> {
    val without = view()
    val with = view(*missing)
    return (0 until COLUMNS * TILE)
      .flatMap { x -> (0 until ROWS * TILE).map { y -> x to y } }
      .filter { (x, y) -> without.getRGB(x, y) != with.getRGB(x, y) }
      .map { (x, y) -> CityLocation(x / TILE, y / TILE) }
      .toSet()
  }

  @Test
  fun marksAMissingRoadOnTheCenterTile() {
    assertThat(changedTiles(SiteNeed.ROAD)).containsExactly(CityLocation(LEFT + 1, TOP + 1))
  }

  @Test
  fun marksMissingPowerOnTheCenterTile() {
    assertThat(changedTiles(SiteNeed.POWER)).containsExactly(CityLocation(LEFT + 1, TOP + 1))
  }

  @Test
  fun marksBothNeedsBesideTheCenter() {
    assertThat(changedTiles(SiteNeed.ROAD, SiteNeed.POWER))
      .containsExactlyInAnyOrder(CityLocation(LEFT, TOP + 1), CityLocation(LEFT + 2, TOP + 1))
  }
}
