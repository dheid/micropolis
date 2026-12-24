package micropolisj.presentation.compose.map

import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.client.maplook.light.ShapedLight
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** When the map lights the shapes of its buildings. */
class SunLightStateTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  @Test
  fun `there is none while the effect is off`() {
    assertThat(state.sunLight(gpu = true)).isNull()
  }

  @Test
  fun `there is none without a GPU`() {
    state.shapedLight = true
    assertThat(state.sunLight(gpu = false)).isNull()
  }

  @Test
  fun `it is the one of the day while the time changes no light`() {
    state.shapedLight = true
    assertThat(state.sunLight(gpu = true)).isEqualTo(ShapedLight.byDay())
  }

  @Test
  fun `there is none in the night look`() {
    state.shapedLight = true
    state.tint = NightTint.night()
    assertThat(state.sunLight(gpu = true)).isNull()
  }
}
