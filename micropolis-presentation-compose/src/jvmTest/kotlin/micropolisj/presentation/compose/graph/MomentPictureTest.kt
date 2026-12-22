package micropolisj.presentation.compose.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.Density
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.statistics.ChronicleEvent
import micropolisj.presentation.client.graph.GraphView
import micropolisj.presentation.client.graph.MomentSort
import micropolisj.presentation.client.graph.PlotArea
import micropolisj.presentation.compose.contrastRatio
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = 300
private const val HEIGHT = 120
private val PLOT = PlotArea(4.0, 30.0, 250.0, 118.0)

/** The lines and symbols of the moments in the plot. */
class MomentPictureTest {
  private fun picture(width: Int, height: Int, draw: ImageComposeScene.() -> Unit): BufferedImage =
    ImageComposeScene(width = width, height = height, density = Density(1f)).let { scene ->
      scene.draw()
      val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
      scene.close()
      ImageIO.read(ByteArrayInputStream(png))
    }

  private fun plot(view: GraphView): BufferedImage =
    picture(WIDTH, HEIGHT) {
      setContent { GraphPlotPicture(view, GraphColors.forTheme(InterfaceTheme.LIGHT), PLOT) }
    }

  private fun symbol(sort: MomentSort): List<Int> {
    val image =
      picture(20, 20) {
        setContent {
          Canvas(androidx.compose.ui.Modifier.fillMaxSize()) {
            drawMoment(sort, Offset(10f, 10f), 10f, Color.Black)
          }
        }
      }
    return image.getRGB(0, 0, 20, 20, null, 0, 20).toList()
  }

  @Test
  fun drawsATornadoAsTheGoldenPicture() {
    val drawn = plot(momentBoard(ChronicleEvent.TORNADO to QUARTER_AGO).view())

    assertThat(GoldenImage("graph-moment").mismatch(drawn)).isEmpty()
  }

  @Test
  fun tellsTheSortsApartByShape() {
    assertThat(MomentSort.entries.map { symbol(it) }).doesNotHaveDuplicates()
  }

  @Test
  fun drawsTheLinesWithEnoughContrastInEveryTheme() {
    val ratios =
      InterfaceTheme.entries.map {
        val colors = GraphColors.forTheme(it)
        contrastRatio(momentLineColor(colors).compositeOver(colors.background), colors.background)
      }

    assertThat(ratios).allSatisfy { assertThat(it).isGreaterThanOrEqualTo(3.0) }
  }
}
