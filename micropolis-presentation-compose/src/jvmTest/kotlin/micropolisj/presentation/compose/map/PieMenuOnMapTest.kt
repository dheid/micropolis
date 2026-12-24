package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseButton
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.awt.event.KeyEvent
import java.util.Locale
import java.util.Random
import java.util.function.Consumer
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.Tunable
import micropolisj.gameplay.setting.Tuning
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.map.DragPan
import micropolisj.presentation.client.map.MapCursor
import micropolisj.presentation.client.map.MapInput
import micropolisj.presentation.client.map.MapPointer
import micropolisj.presentation.client.map.MapWheel
import micropolisj.presentation.client.pie.PieMenu
import micropolisj.presentation.client.setting.WheelMode
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val MAP = "City Map"

/** The pie menu over the large map: the right button and the keys post it and choose a tool. */
@OptIn(ExperimentalTestApi::class)
class PieMenuOnMapTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
  private val chosen = mutableListOf<MicropolisTool>()
  private val pie = PieMenu(state.view, StoppedTimer, { true }, { true }, { chosen.add(it) })

  init {
    val view = state.view
    val tools = RecordingTools()
    val cursor = MapCursor(view, tools)
    val pointer =
      MapPointer(view, tools, cursor, DragPan(view) { false }, state.tools::hideCursor, pie)
    val wheel = MapWheel({ WheelMode.ZOOM }, { _, _, _ -> }, view)
    state.input = MapInput(pointer, wheel, cursor, pie, cursor::show, Consumer { it.run() })
  }

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      MicropolisTheme(InterfaceTheme.LIGHT) { CityMap(state) }
    }
  }

  private fun ComposeUiTest.rightClick() =
    onNodeWithContentDescription(MAP).performMouseInput {
      moveTo(center)
      press(MouseButton.Secondary)
      release(MouseButton.Secondary)
    }

  @Test
  fun showsThePieMenuAfterARightClick() = runComposeUiTest {
    show()

    rightClick()

    onNodeWithContentDescription("Roads").assertExists()
  }

  @Test
  fun choosesTheToolThePointerClicksTowards() = runComposeUiTest {
    show()
    rightClick()

    onNodeWithContentDescription(MAP).performMouseInput {
      moveTo(center + Offset(100f, 0f))
      press()
      release()
    }

    assertThat(chosen).containsExactly(MicropolisTool.ROADS)
  }

  @Test
  fun namesTheHighlightedEntryWithItsPrice() = runComposeUiTest {
    show()
    rightClick()

    onNodeWithContentDescription(MAP).performMouseInput { moveTo(center + Offset(100f, 0f)) }

    onNodeWithText("$10", substring = true).assertExists()
  }

  @Test
  fun namesThePriceOfTheCity() = runComposeUiTest {
    state.tuning = Tuning(mapOf(Tunable.ROAD_COST to 1500))
    show()
    rightClick()

    onNodeWithContentDescription(MAP).performMouseInput { moveTo(center + Offset(100f, 0f)) }

    onNodeWithText("$1,500", substring = true).assertExists()
  }

  @OptIn(InternalComposeUiApi::class)
  @Test
  fun choosesByKeyboard() = runComposeUiTest {
    show()
    onNodeWithContentDescription(MAP).requestFocus()

    onNodeWithContentDescription(MAP).performKeyInput {
      pressKey(Key(KeyEvent.VK_CONTEXT_MENU))
      pressKey(Key.DirectionLeft)
      pressKey(Key.DirectionRight)
      pressKey(Key.Enter)
    }

    assertThat(chosen).containsExactly(MicropolisTool.BULLDOZER)
  }
}
