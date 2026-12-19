package micropolisj.presentation.compose.graph

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.abs
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.graph.GraphView
import micropolisj.presentation.client.graph.PlotArea
import micropolisj.presentation.client.graph.TimePeriod
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = 300
private const val HEIGHT = 120
private const val TOLERANCE = 4
private val AREA = PlotArea(4.0, 30.0, 250.0, 118.0)
private val SHOTS = File("build/reports/compose-shots")

/** The curves of a seeded history, without text, which depends on the fonts of the system. */
class GraphPictureRenderingTest {
  private fun viewOf(period: TimePeriod): GraphView {
    val board = seededBoard()
    board.setPeriod(period)
    board.toggle(micropolisj.presentation.client.graph.GraphData.RESPOP)
    board.toggle(micropolisj.presentation.client.graph.GraphData.CRIME)
    return board.view()
  }

  private fun render(view: GraphView, theme: InterfaceTheme, name: String): BufferedImage {
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT, density = Density(1f)) {
        GraphPlotPicture(view, GraphColors.forTheme(theme), AREA)
      }
    val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
    scene.close()
    SHOTS.mkdirs()
    File(SHOTS, "graph-plot-$name-$theme.png").writeBytes(png)
    return ImageIO.read(ByteArrayInputStream(png))
  }

  private fun differing(first: BufferedImage, second: BufferedImage): Int =
    (0 until HEIGHT).sumOf { y ->
      (0 until WIDTH).count { x ->
        val a = first.getRGB(x, y)
        val b = second.getRGB(x, y)
        (0..24 step 8).any { shift ->
          abs(((a shr shift) and 0xFF) - ((b shr shift) and 0xFF)) > TOLERANCE
        }
      }
    }

  private fun golden(name: String): BufferedImage =
    ImageIO.read(checkNotNull(javaClass.getResourceAsStream("/graph/$name.png")) { name })

  @Test
  fun drawsTheShortRangeAsTheGoldenPicture() {
    val drawn = render(viewOf(TimePeriod.TEN_YEARS), InterfaceTheme.LIGHT, "ten-years")

    assertThat(differing(drawn, golden("ten-years"))).isZero()
  }

  @Test
  fun drawsTheLongRangeAsTheGoldenPicture() {
    val drawn = render(viewOf(TimePeriod.ONETWENTY_YEARS), InterfaceTheme.LIGHT, "onetwenty-years")

    assertThat(differing(drawn, golden("onetwenty-years"))).isZero()
  }

  @Test
  fun paintsThePlotInTheBackgroundOfTheDarkTheme() {
    val drawn = render(viewOf(TimePeriod.TEN_YEARS), InterfaceTheme.DARK, "ten-years")

    assertThat(drawn.getRGB(AREA.left().toInt() + 2, AREA.top().toInt() + 2) and 0xFFFFFF)
      .isEqualTo(0x1e1e1e)
  }

  @Test
  fun drawsEveryCurveAnotherWay() {
    val styles = micropolisj.presentation.client.graph.GraphData.entries.map { dashOf(it) }

    assertThat(styles).doesNotHaveDuplicates()
  }
}
