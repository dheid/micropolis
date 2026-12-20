package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.function.Consumer
import micropolisj.presentation.client.map.DragPan
import micropolisj.presentation.client.map.MapCursor
import micropolisj.presentation.client.map.MapInput
import micropolisj.presentation.client.map.MapPointer
import micropolisj.presentation.client.map.MapWheel
import micropolisj.presentation.client.pie.PieMenu
import micropolisj.presentation.client.setting.WheelMode
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SIDE = 240

/** Fireworks over the large map celebrate a new class of the city. */
@OptIn(ExperimentalTestApi::class)
class CelebrationOnMapTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  private fun ComposeUiTest.showMap(gpu: Boolean = true) {
    mainClock.autoAdvance = false
    setContent {
      CompositionLocalProvider(
        LocalGuiLocale provides Locale.ENGLISH,
        LocalGpuRendering provides gpu,
      ) {
        // small, because the software renderer of the tests computes every pixel of a burst
        Box(Modifier.size(SIDE.dp)) { CityMap(state) }
      }
    }
    mainClock.advanceTimeBy(100)
  }

  private fun ComposeUiTest.mapPixels(): List<Color> =
    onNodeWithTag("map").captureToImage().toPixelMap().let { it.all() }

  private fun PixelMap.all(): List<Color> =
    (0 until height).flatMap { y -> (0 until width).map { x -> this[x, y] } }

  private fun ComposeUiTest.celebrate(millis: Long) {
    runOnIdle { state.celebrate() }
    mainClock.advanceTimeBy(millis)
  }

  private fun brightness(color: Color): Float = color.red + color.green + color.blue

  private fun ComposeUiTest.changes(millis: Long): List<Float> {
    val before = mapPixels()
    celebrate(millis)
    return mapPixels().zip(before) { after, was -> brightness(after) - brightness(was) }
  }

  @Test
  fun `leaves no show while celebrations are off`() {
    state.celebrate()

    assertThat(state.fireworks).isNull()
  }

  @Test
  fun `leaves no show with reduced motion`() {
    state.celebrations = true
    state.setReducedMotion(true)

    state.celebrate()

    assertThat(state.fireworks).isNull()
  }

  @Test
  fun `ends the show when motion is reduced`() {
    state.celebrations = true
    state.celebrate()

    state.setReducedMotion(true)

    assertThat(state.fireworks).isNull()
  }

  @Test
  fun `starts a new show for a second milestone`() {
    state.celebrations = true
    state.celebrate()
    val first = state.fireworks

    state.celebrate()

    assertThat(state.fireworks).isNotNull().isNotSameAs(first)
  }

  @Test
  fun `adds light to the map`() = runComposeUiTest {
    state.celebrations = true
    showMap()

    val changes = changes(800)

    assertThat(changes).anyMatch { it > 0 }.noneMatch { it < 0 }
  }

  @Test
  fun `draws the map as before after the show`() = runComposeUiTest {
    state.celebrations = true
    showMap()

    val changes = changes(4300)

    assertThat(changes).containsOnly(0f)
  }

  @Test
  fun `asks for no frame after the show`() = runComposeUiTest {
    state.celebrations = true
    showMap()
    celebrate(4300)

    mainClock.autoAdvance = true
    waitForIdle()

    assertThat(state.fireworks).isNull()
  }

  @Test
  fun `draws nothing without a GPU`() = runComposeUiTest {
    state.celebrations = true
    showMap(gpu = false)

    val changes = changes(800)

    assertThat(changes).containsOnly(0f)
  }

  @Test
  fun `hands a click on the map to the tool during the fireworks`() = runComposeUiTest {
    val tools = RecordingTools()
    val view = state.view
    val cursor = MapCursor(view, tools)
    val pie = PieMenu(view, StoppedTimer, { false }, {})
    val pointer = MapPointer(view, tools, cursor, DragPan(view) { false }, {}, pie)
    val wheel = MapWheel({ WheelMode.ZOOM }, { _, _, _ -> }, view)
    state.input = MapInput(pointer, wheel, cursor, pie, cursor::show, Consumer { it.run() })
    state.celebrations = true
    showMap()
    celebrate(800)

    onNodeWithTag("map").performMouseInput { click(center) }
    mainClock.advanceTimeBy(100)

    assertThat(tools.calls).anyMatch { it.startsWith("begin") }
  }
}
