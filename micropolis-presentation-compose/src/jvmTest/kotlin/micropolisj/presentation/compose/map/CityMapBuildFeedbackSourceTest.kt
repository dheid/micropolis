package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.foundation.map.CityRect
import micropolisj.gameplay.City
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.maplook.motion.BuildFeedback
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The dust of a tool is a particle source of the map that settles when it is gone. */
class CityMapBuildFeedbackSourceTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
  private val zone = CityRect(1, 1, 3, 3)

  init {
    state.showMotion(true)
  }

  @Test
  fun `shows nothing while the switch is off`() {
    state.toolApplied(MicropolisTool.RESIDENTIAL, zone)

    assertThat(state.particlesToShow(gpu = true)).isNull()
  }

  @Test
  fun `shows the dust of a tool that was used`() {
    state.buildFeedback = true
    state.toolApplied(MicropolisTool.RESIDENTIAL, zone)

    assertThat(state.particlesToShow(gpu = true)?.isSettled).isFalse()
  }

  @Test
  fun `shows no dust without a GPU`() {
    state.buildFeedback = true
    state.toolApplied(MicropolisTool.RESIDENTIAL, zone)

    assertThat(state.particlesToShow(gpu = false)).isNull()
  }

  @Test
  fun `needs no frame once the dust is gone`() {
    state.buildFeedback = true
    state.toolApplied(MicropolisTool.RESIDENTIAL, zone)
    val dust = state.particlesToShow(gpu = true)
    dust?.advance(BuildFeedback.DUST_MILLIS)

    assertThat(dust?.isSettled).isTrue()
  }

  @Test
  fun `remembers no dust made while the switch was off`() {
    state.toolApplied(MicropolisTool.RESIDENTIAL, zone)
    state.buildFeedback = true

    assertThat(state.particlesToShow(gpu = true)?.isSettled).isTrue()
  }

  @Test
  fun `forgets the dust when the switch goes off`() {
    state.buildFeedback = true
    state.toolApplied(MicropolisTool.RESIDENTIAL, zone)
    state.buildFeedback = false
    state.buildFeedback = true

    assertThat(state.particlesToShow(gpu = true)?.isSettled).isTrue()
  }

  @Test
  fun `makes no dust with reduced motion`() {
    state.buildFeedback = true
    state.setReducedMotion(true)
    state.toolApplied(MicropolisTool.RESIDENTIAL, zone)
    state.setReducedMotion(false)

    assertThat(state.particlesToShow(gpu = true)?.isSettled).isTrue()
  }

  @Test
  fun `makes no dust while the game is paused`() {
    state.buildFeedback = true
    state.showMotion(false)
    state.toolApplied(MicropolisTool.RESIDENTIAL, zone)
    state.showMotion(true)

    assertThat(state.particlesToShow(gpu = true)?.isSettled).isTrue()
  }
}
