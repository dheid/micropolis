package micropolisj.presentation.compose.effect

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performMouseInput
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
import micropolisj.presentation.compose.map.CityMap
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.map.IDENTITY_EFFECT
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.map.RecordingTools
import micropolisj.presentation.compose.map.StoppedTimer
import micropolisj.presentation.compose.map.TILE
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The picture of the tools lies above the map with an effect, but takes no clicks from it. */
@OptIn(ExperimentalTestApi::class)
class MapPostEffectInputTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
  private val tools = RecordingTools()

  init {
    val view = state.view
    val cursor = MapCursor(view, tools)
    val pie = PieMenu(view, StoppedTimer, { false }, {})
    val pointer =
      MapPointer(view, tools, cursor, DragPan(view) { false }, state.tools::hideCursor, pie)
    val wheel = MapWheel({ WheelMode.ZOOM }, { _, _, _ -> }, view)
    state.input = MapInput(pointer, wheel, cursor, pie, cursor::show, Consumer { it.run() })
    state.postEffects = listOf(MapPostEffect(IDENTITY_EFFECT))
  }

  @Test
  fun `passes a click on to the tool`() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(
        LocalGuiLocale provides Locale.ENGLISH,
        LocalGpuRendering provides true,
      ) {
        CityMap(state)
      }
    }

    onNodeWithContentDescription("City Map").performMouseInput {
      val middle = (10 * TILE + TILE / 2) * density
      moveTo(Offset(middle, middle))
      press()
      release()
    }

    assertThat(tools.calls).contains("begin 10,10", "finish")
  }
}
