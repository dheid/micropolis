package micropolisj.presentation.compose.map

import micropolisj.presentation.client.chalk.ChalkLine
import micropolisj.presentation.client.chalk.ChalkPoint
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 40 * TILE
private const val HEIGHT = 32 * TILE
private const val WHITE = 0xFFFFFFFF.toInt()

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

  @Test
  fun drawsATapOfTheChalkAsADot() {
    val drawn = drawnWith(ChalkPoint.centreOf(2, 3))

    assertThat(drawn.getRGB(2 * TILE + TILE / 2, 3 * TILE + TILE / 2)).isEqualTo(WHITE)
  }
}
