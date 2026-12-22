package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import java.util.function.Consumer
import micropolisj.gameplay.City
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.chalk.ChalkPen
import micropolisj.presentation.client.map.DragPan
import micropolisj.presentation.client.map.MapCursor
import micropolisj.presentation.client.map.MapInput
import micropolisj.presentation.client.map.MapPointer
import micropolisj.presentation.client.map.MapWheel
import micropolisj.presentation.client.pie.PieMenu
import micropolisj.presentation.client.setting.WheelMode
import micropolisj.presentation.client.tool.PointerTools
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val MAP = "City Map"

/** The player draws on the large map with the chalk, hides the drawing and loses it with a city. */
@OptIn(ExperimentalTestApi::class)
class ChalkOnMapTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
  private val chalkPen = ChalkPen(state.chalk)

  init {
    chalkPen.take(MicropolisTool.CHALK)
    val view = state.view
    val recording = RecordingTools()
    val tools: PointerTools =
      object : PointerTools by recording {
        override fun getPen(): ChalkPen = chalkPen
      }
    val cursor = MapCursor(view, tools)
    val pie = PieMenu(view, StoppedTimer, { false }, { true }, {})
    val pointer =
      MapPointer(view, tools, cursor, DragPan(view) { false }, state.tools::hideCursor, pie)
    val wheel = MapWheel({ WheelMode.ZOOM }, { _, _, _ -> }, view)
    state.input = MapInput(pointer, wheel, cursor, pie, cursor::show, Consumer { it.run() })
  }

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { CityMap(state) }
  }

  private fun ComposeUiTest.drawAcross() =
    onNodeWithContentDescription(MAP).performMouseInput {
      moveTo(center)
      press()
      moveBy(Offset(100f, 0f))
      release()
    }

  private fun ComposeUiTest.whiteRightOfTheMiddle(): Boolean {
    val image = onNodeWithContentDescription(MAP).captureToImage().toPixelMap()
    val color = image[image.width / 2 + 50, image.height / 2]
    return color.red == 1f && color.green == 1f && color.blue == 1f
  }

  @Test
  fun showsTheLineThatThePointerDraws() = runComposeUiTest {
    show()

    drawAcross()

    assertThat(whiteRightOfTheMiddle()).isTrue()
  }

  @Test
  fun hidesTheLineWithTheOverlay() = runComposeUiTest {
    show()
    drawAcross()

    state.chalk.showOverlay(false)

    assertThat(whiteRightOfTheMiddle()).isFalse()
  }

  @Test
  fun forgetsTheChalkWithTheCity() = runComposeUiTest {
    show()
    drawAcross()

    state.showCity(City(Random(2)).mapSource)

    assertThat(state.chalk.lines()).isEmpty()
  }
}
