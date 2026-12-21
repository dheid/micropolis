package micropolisj.presentation.compose.map

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** When the loops blend between two steps: the switch, a GPU, a running game, normal motion. */
class BlendedAnimationsGateTest {
  private val state =
    CityMapState(builtCity().mapSource, TILE, StoppedTimer).apply {
      blendedAnimations = true
      showMotion(true)
    }

  @Test
  fun `is off at first`() {
    assertThat(CityMapState(builtCity().mapSource, TILE, StoppedTimer).blendedAnimations).isFalse()
  }

  @Test
  fun `blends with the switch on, a GPU and a running game`() {
    assertThat(blendsAnimations(state, gpu = true)).isTrue()
  }

  @Test
  fun `jumps with the switch off`() {
    state.blendedAnimations = false

    assertThat(blendsAnimations(state, gpu = true)).isFalse()
  }

  @Test
  fun `jumps without a GPU`() {
    assertThat(blendsAnimations(state, gpu = false)).isFalse()
  }

  @Test
  fun `jumps while the game is paused`() {
    state.showMotion(false)

    assertThat(blendsAnimations(state, gpu = true)).isFalse()
  }

  @Test
  fun `jumps with reduced motion`() {
    state.showMotion(true)
    state.setReducedMotion(true)

    assertThat(blendsAnimations(state, gpu = true)).isFalse()
  }
}
