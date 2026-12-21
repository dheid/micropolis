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
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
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

private const val CENTER = 120
private const val SIDE = 240

/** An explosion sends a shock wave over the large map. */
@OptIn(ExperimentalTestApi::class)
class ShockWaveOnMapTest {
  private val events = RecordedEvents()
  private val state = CityMapState(builtCity().mapSource.hearing(events), TILE, StoppedTimer)

  private fun ComposeUiTest.showMap(gpu: Boolean = true) {
    mainClock.autoAdvance = false
    setContent {
      CompositionLocalProvider(
        LocalGuiLocale provides Locale.ENGLISH,
        LocalGpuRendering provides gpu,
      ) {
        // small, because every frame runs the map shader for each pixel in the software renderer
        Box(Modifier.size(SIDE.dp)) { CityMap(state) }
      }
    }
    mainClock.advanceTimeBy(100)
  }

  private fun ComposeUiTest.mapPixels(): PixelMap =
    onNodeWithTag("map").captureToImage().toPixelMap()

  private fun PixelMap.all(): List<Color> =
    (0 until height).flatMap { y -> (0 until width).map { x -> this[x, y] } }

  private fun ComposeUiTest.explode() {
    runOnIdle { events.send { it.spriteMoved(ExplosionSpriteStub(CENTER, CENTER)) } }
  }

  private fun ComposeUiTest.afterExplosion(millis: Long): Pair<PixelMap, PixelMap> {
    val before = mapPixels()
    explode()
    mainClock.advanceTimeBy(millis)
    return before to mapPixels()
  }

  private fun allowInput() {
    val view = state.view
    val cursor = MapCursor(view, RecordingTools())
    val pie = PieMenu(view, StoppedTimer, { false }, {})
    val pointer = MapPointer(view, RecordingTools(), cursor, DragPan(view) { false }, {}, pie)
    val wheel = MapWheel({ WheelMode.ZOOM }, { _, _, _ -> }, view)
    state.input = MapInput(pointer, wheel, cursor, pie, cursor::show, Consumer { it.run() })
  }

  @Test
  fun `keeps the focus of the map while the wave runs`() = runComposeUiTest {
    allowInput()
    state.shockWaves = true
    showMap()
    onNodeWithTag("map").requestFocus()

    afterExplosion(300)

    onNodeWithTag("map").assertIsFocused()
  }

  @Test
  fun `bends the map on the ring`() = runComposeUiTest {
    state.shockWaves = true
    showMap()

    val (before, after) = afterExplosion(300)

    assertThat(after.all()).isNotEqualTo(before.all())
  }

  @Test
  fun `leaves the center of the ring`() = runComposeUiTest {
    state.shockWaves = true
    showMap()

    val (before, after) = afterExplosion(300)

    assertThat(after[CENTER, CENTER]).isEqualTo(before[CENTER, CENTER])
  }

  @Test
  fun `draws the map as before after the wave`() = runComposeUiTest {
    state.shockWaves = true
    showMap()

    val (before, after) = afterExplosion(700)

    assertThat(after.all()).isEqualTo(before.all())
  }

  @Test
  fun `takes the wave out of the effects after it`() = runComposeUiTest {
    state.shockWaves = true
    showMap()

    afterExplosion(700)

    assertThat(state.postEffects).isEmpty()
  }

  @Test
  fun `runs the wave as the first effect`() = runComposeUiTest {
    state.shockWaves = true
    state.tiltShift = true
    showMap()

    afterExplosion(300)

    assertThat(state.postEffects.first().sksl).isEqualTo(SHOCK_WAVE_EFFECT)
  }

  @Test
  fun `draws no wave while it is switched off`() = runComposeUiTest {
    showMap()

    afterExplosion(300)

    assertThat(state.postEffects).isEmpty()
  }

  @Test
  fun `draws no wave with reduced motion`() = runComposeUiTest {
    state.shockWaves = true
    state.setReducedMotion(true)
    showMap()

    afterExplosion(300)

    assertThat(state.postEffects).isEmpty()
  }

  @Test
  fun `draws no wave without a GPU`() = runComposeUiTest {
    state.shockWaves = true
    showMap(gpu = false)

    afterExplosion(300)

    assertThat(state.postEffects).isEmpty()
  }

  @Test
  fun `takes the wave out when it is switched off while it runs`() = runComposeUiTest {
    state.shockWaves = true
    showMap()
    afterExplosion(300)

    state.shockWaves = false
    mainClock.advanceTimeBy(100)

    assertThat(state.postEffects).isEmpty()
  }
}
