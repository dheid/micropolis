package micropolisj.presentation.compose.map

import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.client.maplook.effect.MiniMapLook
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The look of the small map that the state hands to the side panel. */
class MiniMapLookStateTest {
  private val city = builtCity()
  private val state = CityMapState(city.mapSource, TILE, StoppedTimer)

  @Test
  fun givesNoLookWhileTheSwitchIsOff() {
    assertThat(state.miniMapLook()).isNull()
  }

  @Test
  fun givesTheLightOfTheDayWithoutATint() {
    state.gpuMiniMap = true

    assertThat(state.miniMapLook()).isEqualTo(MiniMapLook.neutral())
  }

  @Test
  fun givesTheLightOfTheNightWithTheNightTint() {
    state.gpuMiniMap = true
    state.tint = NightTint.night()

    assertThat(state.miniMapLook()).isEqualTo(MiniMapLook.night())
  }

  @Test
  fun letsTheMapMoveWhileTheGameRuns() {
    state.gpuMiniMap = true
    state.showMotion(true)

    assertThat(state.miniMapLook()?.isMoving).isTrue()
  }

  @Test
  fun letsNothingMoveWithReducedMotion() {
    state.gpuMiniMap = true
    state.showMotion(true)
    state.setReducedMotion(true)

    assertThat(state.miniMapLook()?.isMoving).isFalse()
  }
}
