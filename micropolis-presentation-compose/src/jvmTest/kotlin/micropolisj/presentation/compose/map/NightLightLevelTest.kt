package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.client.maplook.light.LightLevel
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val NIGHT_WEEK = 3

class NightLightLevelTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)

  @Test
  fun `the lights are off at first`() {
    assertThat(state.nightLights).isFalse()
  }

  @Test
  fun `the lights are out while the tint is that of the day`() {
    assertThat(state.lightLevel(true)).isZero()
  }

  @Test
  fun `the lights burn fully under the night tint`() {
    state.tint = NightTint.night()

    assertThat(state.lightLevel(true)).isEqualTo(1f)
  }

  @Test
  fun `the lights follow the day light when it is on`() {
    state.dayLight = true
    state.showCityTime(NIGHT_WEEK)

    assertThat(state.lightLevel(true)).isEqualTo(LightLevel.forMix(checkNotNull(state.dayLightMix)))
  }

  @Test
  fun `the lights burn well in the night of the day light`() {
    state.dayLight = true
    state.showCityTime(NIGHT_WEEK)

    assertThat(state.lightLevel(true)).isGreaterThan(0.5f)
  }

  @Test
  fun `the lights are out without a GPU`() {
    state.tint = NightTint.night()

    assertThat(state.lightLevel(false)).isZero()
  }
}
