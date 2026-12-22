package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.compose.map.layers.LocalMapProbe
import micropolisj.presentation.compose.map.layers.MapGroup
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SETTLE_MILLIS = 100L
private const val IDLE_MILLIS = 2000L

/** How much faster than the clock the smoke moves, so that few frames are drawn. */
private const val SPEED = 8

/** When the map draws the still plumes again. */
@OptIn(ExperimentalTestApi::class)
class StillPlumeStateTest {
  private val counter = MapDrawCounter()
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  private fun ComposeUiTest.show(gpu: Boolean) {
    mainClock.autoAdvance = false
    state.graphics = GraphicsSet.modern()
    setContent {
      CompositionLocalProvider(LocalMapProbe provides counter) {
        SmallMap(state, gpu, speed = SPEED)
      }
    }
    mainClock.advanceTimeBy(SETTLE_MILLIS)
  }

  private fun ComposeUiTest.drawnIn(millis: Long): Set<MapGroup> {
    counter.forget()
    mainClock.advanceTimeBy(millis)
    return counter.groups
  }

  // the view on the coal power plant, long enough for its first puff
  private fun ComposeUiTest.showSmokingPlant() {
    state.chimneySmoke = true
    state.particlesRunning = true
    show(gpu = true)
    state.view.scrollTo(16 * TILE, 20 * TILE)
    mainClock.advanceTimeBy(SETTLE_MILLIS * 3)
  }

  @Test
  fun `draws no frame while nothing changes`() = runComposeUiTest {
    show(gpu = false)

    assertThat(drawnIn(IDLE_MILLIS)).isEmpty()
  }

  @Test
  fun `draws the plumes again for a new date, with which a factory may have lost its power`() =
    runComposeUiTest {
      show(gpu = false)
      counter.forget()

      state.showDate()
      mainClock.advanceTimeBy(SETTLE_MILLIS)

      assertThat(counter.groups).containsExactly(MapGroup.LIGHTS)
    }

  @Test
  fun `draws the plumes again when the smoke of a chimney left behind is gone`() =
    runComposeUiTest {
      showSmokingPlant()
      state.view.scrollTo(0, 0)
      mainClock.advanceTimeByFrame()
      mainClock.advanceTimeByFrame()

      assertThat(drawnIn(IDLE_MILLIS)).containsExactly(MapGroup.LIGHTS)
    }

  @Test
  fun `draws the plumes for no puff while the view stays`() = runComposeUiTest {
    showSmokingPlant()

    assertThat(drawnIn(IDLE_MILLIS)).doesNotContain(MapGroup.LIGHTS)
  }
}
