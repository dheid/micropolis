package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import java.io.File
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.client.graph.GraphData
import micropolisj.presentation.client.graph.TimePeriod
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.testing.OtherThread
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = 480
private const val HEIGHT = 176
private val SHOTS = File("build/reports/compose-shots")

/**
 * Renders the whole graphs pane off screen in each theme at 100 % and 200 % and keeps the pictures
 * in `build/reports/compose-shots/`, so that a pull request can show them without the game.
 */
class GraphScreenShotTest {
  private fun seededLongRange(): GraphBoard {
    val board = seededBoard()
    board.setPeriod(TimePeriod.ONETWENTY_YEARS)
    board.toggle(GraphData.RESPOP)
    return board
  }

  private fun shoot(
    theme: InterfaceTheme,
    zoom: Float,
    board: GraphBoard = seededLongRange(),
  ): ByteArray {
    val scene =
      ImageComposeScene(
        width = (WIDTH * zoom).toInt(),
        height = (HEIGHT * zoom).toInt(),
        density = Density(1f),
      ) {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          InterfaceScale(zoom) { GraphScreen(board, theme) }
        }
      }
    val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
    scene.close()
    SHOTS.mkdirs()
    File(SHOTS, "graphs-$theme-${(zoom * 100).toInt()}.png").writeBytes(png)
    return png
  }

  @Test
  fun drawsTheSameOnAnotherThread() {
    val board = seededLongRange()
    val here = shoot(InterfaceTheme.LIGHT, 1f, board)

    assertThat(OtherThread.call { shoot(InterfaceTheme.LIGHT, 1f, board) }).isEqualTo(here)
  }

  @Test
  fun rendersEveryThemeAtBothSizes() {
    val sizes = InterfaceTheme.entries.flatMap { theme -> listOf(1f, 2f).map { shoot(theme, it) } }

    assertThat(sizes).allSatisfy { assertThat(it).isNotEmpty() }
  }
}
