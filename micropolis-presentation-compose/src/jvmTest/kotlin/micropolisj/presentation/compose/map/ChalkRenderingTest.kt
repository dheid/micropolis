package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.Color
import micropolisj.presentation.client.chalk.ChalkLine
import micropolisj.presentation.client.chalk.ChalkPoint
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.contrastRatio
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 40 * TILE
private const val HEIGHT = 32 * TILE
private const val WHITE = 0xFFFFFFFF.toInt()
private const val RIM_OFFSET = 2
private const val VISIBLE = 3.0

/** The chalk is drawn over the map as the original drew it: white, three units wide. */
class ChalkRenderingTest {
  private val layer = layerOf(builtCity())

  private fun drawnWith(vararg points: ChalkPoint) =
    drawn(layer, WIDTH, HEIGHT, chalk = listOf(ChalkLine(points.toList())))

  @Test
  fun drawsALineOfChalkWhiteOverTheMap() {
    val drawn = drawnWith(ChalkPoint.centreOf(2, 3), ChalkPoint.centreOf(8, 3))

    assertThat(drawn.getRGB(5 * TILE, 3 * TILE + TILE / 2)).isEqualTo(WHITE)
  }

  // the pixels just above and below a level line, which end at the ground
  private fun besideTheLine(set: GraphicsSet): List<Color> {
    val line = ChalkLine(listOf(ChalkPoint.centreOf(2, 3), ChalkPoint.centreOf(8, 3)))
    val map =
      drawn(layerOf(builtCity(), sheets = TileSheets(set)), WIDTH, HEIGHT, chalk = listOf(line))
    val middle = 3 * TILE + TILE / 2
    return listOf(middle - RIM_OFFSET - 1, middle + RIM_OFFSET).map {
      Color(map.getRGB(5 * TILE, it))
    }
  }

  @Test
  fun givesTheChalkADarkRimOnTheLightMeadowOfTheModernSet() {
    assertThat(besideTheLine(GraphicsSet.modern())).allMatch {
      contrastRatio(it, Color.White) >= VISIBLE
    }
  }

  @Test
  fun leavesTheChalkOfTheClassicSetWithoutARim() {
    val ground = drawn(layer, WIDTH, HEIGHT)
    val middle = 3 * TILE + TILE / 2

    assertThat(besideTheLine(GraphicsSet.classic()))
      .isEqualTo(
        listOf(middle - RIM_OFFSET - 1, middle + RIM_OFFSET).map {
          Color(ground.getRGB(5 * TILE, it))
        }
      )
  }

  @Test
  fun drawsATapOfTheChalkAsADot() {
    val drawn = drawnWith(ChalkPoint.centreOf(2, 3))

    assertThat(drawn.getRGB(2 * TILE + TILE / 2, 3 * TILE + TILE / 2)).isEqualTo(WHITE)
  }
}
