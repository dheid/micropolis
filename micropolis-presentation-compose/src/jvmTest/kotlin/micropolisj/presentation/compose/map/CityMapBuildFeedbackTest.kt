package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.map.CityRect
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.maplook.motion.BuildBounce
import micropolisj.presentation.client.maplook.motion.BuildFeedback
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The large map answers a tool that was used with dust and a bounce, as far as it is allowed. */
@OptIn(ExperimentalTestApi::class)
class CityMapBuildFeedbackTest {
  private val curtain = Curtain()
  private val zone = CityRect(1, 1, 3, 3)

  /** The pixels of the map [millis] after a zone was built, with these settings. */
  private fun pixels(
    millis: Int,
    on: Boolean = true,
    running: Boolean = true,
    reduced: Boolean = false,
    gpu: Boolean = true,
    tool: MicropolisTool = MicropolisTool.RESIDENTIAL,
  ): IntArray =
    drawn.getOrPut(listOf(millis, on, running, reduced, gpu, tool)) {
      draw(millis, on, running, reduced, gpu, tool)
    }

  private fun draw(
    millis: Int,
    on: Boolean,
    running: Boolean,
    reduced: Boolean,
    gpu: Boolean,
    tool: MicropolisTool,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      mainClock.autoAdvance = false
      val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)
      state.buildFeedback = on
      state.particlesRunning = running
      state.setReducedMotion(reduced)
      setContent {
        SmallMap(state, gpu, curtain = curtain)
      }
      curtain.pass(mainClock, 100)
      state.toolApplied(tool, zone)
      curtain.pass(mainClock, millis.toLong())
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  private val withoutSwitch: IntArray
    get() = pixels(millis = 100, on = false)

  @Test
  fun `draws dust and a bounce right after a zone was built`() {
    assertThat(pixels(millis = 100)).isNotEqualTo(withoutSwitch)
  }

  @Test
  fun `still draws the dust after the bounce`() {
    assertThat(pixels(millis = BuildBounce.BOUNCE_MILLIS + 100)).isNotEqualTo(withoutSwitch)
  }

  @Test
  fun `draws the same map as without the switch once the dust is gone`() {
    assertThat(pixels(millis = BuildFeedback.DUST_MILLIS + 100))
      .isEqualTo(pixels(millis = BuildFeedback.DUST_MILLIS + 100, on = false))
  }

  @Test
  fun `draws nothing with the switch off`() {
    assertThat(pixels(millis = 100, on = false)).isEqualTo(pixels(millis = 0, on = false))
  }

  @Test
  fun `draws nothing while the game is paused`() {
    assertThat(pixels(millis = 100, running = false)).isEqualTo(withoutSwitch)
  }

  @Test
  fun `draws nothing with reduced motion`() {
    assertThat(pixels(millis = 100, reduced = true))
      .isEqualTo(pixels(millis = 100, on = false, reduced = true))
  }

  @Test
  fun `draws nothing without a GPU`() {
    assertThat(pixels(millis = 100, gpu = false))
      .isEqualTo(pixels(millis = 100, on = false, gpu = false))
  }

  @Test
  fun `draws dust for a stroke of road`() {
    assertThat(pixels(millis = 100, tool = MicropolisTool.ROADS)).isNotEqualTo(withoutSwitch)
  }

  private companion object {
    // several tests compare with the same picture, so each is drawn only once
    val drawn = mutableMapOf<List<Any>, IntArray>()
  }
}
