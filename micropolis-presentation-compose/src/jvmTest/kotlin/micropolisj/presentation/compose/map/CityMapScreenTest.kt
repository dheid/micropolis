package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseButton
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import java.util.function.Consumer
import micropolisj.gameplay.City
import micropolisj.presentation.client.map.DragPan
import micropolisj.presentation.client.map.MapCursor
import micropolisj.presentation.client.map.MapInput
import micropolisj.presentation.client.map.MapPointer
import micropolisj.presentation.client.map.MapWheel
import micropolisj.presentation.client.pie.PieMenu
import micropolisj.presentation.client.setting.WheelMode
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.effect.fallingField
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val MAP = "City Map"

/** The large map passes the pointer, the wheel and the keys on to the tools. */
@OptIn(ExperimentalTestApi::class)
class CityMapScreenTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
  private val tools = RecordingTools()
  private val zooms = mutableListOf<Int>()

  init {
    val view = state.view
    val cursor = MapCursor(view, tools)
    val pie = PieMenu(view, StoppedTimer, { false }, { true }, {})
    val pointer =
      MapPointer(view, tools, cursor, DragPan(view) { false }, state.tools::hideCursor, pie)
    val wheel = MapWheel({ WheelMode.ZOOM }, { direction, _, _ -> zooms.add(direction) }, view)
    state.input = MapInput(pointer, wheel, cursor, pie, cursor::show, Consumer { it.run() })
  }

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { CityMap(state) }
  }

  /** The middle of the tile in column and row [tile], in pixels of the screen. */
  private fun ComposeUiTest.tile(tile: Int) =
    Offset((tile * TILE + TILE / 2) * density.density, (tile * TILE + TILE / 2) * density.density)

  @Test
  fun beginsAndFinishesAStrokeWithThePrimaryButton() = runComposeUiTest {
    show()

    onNodeWithContentDescription(MAP).performMouseInput {
      moveTo(tile(10))
      press()
      release()
    }

    assertThat(tools.calls).contains("begin 10,10", "finish")
  }

  @Test
  fun beginsAStrokeBelowRunningParticles() = runComposeUiTest {
    state.particles = fallingField()
    state.particlesRunning = true
    mainClock.autoAdvance = false
    show()
    mainClock.advanceTimeBy(100)

    onNodeWithContentDescription(MAP).performMouseInput {
      moveTo(tile(10))
      press()
      release()
    }

    assertThat(tools.calls).contains("begin 10,10")
  }

  @Test
  fun asksWhatStandsOnATileWithTheSecondaryButton() = runComposeUiTest {
    show()

    onNodeWithContentDescription(MAP).performMouseInput {
      moveTo(tile(4))
      press(MouseButton.Secondary)
      release(MouseButton.Secondary)
    }

    assertThat(tools.calls).contains("query 4,4")
  }

  @Test
  fun zoomsWithTheWheel() = runComposeUiTest {
    show()

    onNodeWithContentDescription(MAP).performMouseInput {
      moveTo(tile(4))
      scroll(-1f)
    }

    assertThat(zooms).isNotEmpty()
  }

  @Test
  fun beginsAStrokeWithTheEnterKey() = runComposeUiTest {
    show()
    val map = onNodeWithContentDescription(MAP)

    map.requestFocus()
    map.performKeyInput { pressKey(Key.Enter) }

    assertThat(tools.calls).anyMatch { it.startsWith("begin") }
  }

  @Test
  fun movesTheKeyboardCursorWithTheArrowKeys() = runComposeUiTest {
    show()
    val map = onNodeWithContentDescription(MAP)
    map.requestFocus()
    tools.calls.clear()

    map.performKeyInput { pressKey(Key.DirectionRight) }

    assertThat(tools.calls).isNotEmpty().allMatch { it.startsWith("show") }
  }

  @Test
  fun scrollsTheViewWhenTheMapIsLargerThanTheScreen() = runComposeUiTest {
    show()

    state.view.scrollTo(TILE * 3, 0)

    assertThat(state.view.originX).isEqualTo(TILE * 3)
  }
}
