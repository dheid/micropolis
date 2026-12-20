package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.client.maplook.light.BuildingShadow
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val DAY_WEEK = 1
private const val NIGHT_WEEK = 3

class BuildingShadowLevelTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)

  @Test
  fun `the shadows are off at first`() {
    assertThat(state.buildingShadows).isFalse()
  }

  @Test
  fun `the shadows are full while the tint is that of the day`() {
    assertThat(state.shadowLevel(true)).isEqualTo(1f)
  }

  @Test
  fun `there are no shadows under the night tint`() {
    state.tint = NightTint.night()

    assertThat(state.shadowLevel(true)).isZero()
  }

  @Test
  fun `the shadows follow the day light when it is on`() {
    state.dayLight = true
    state.showCityTime(NIGHT_WEEK - 1)

    assertThat(state.shadowLevel(true))
      .isEqualTo(BuildingShadow.forMix(checkNotNull(state.dayLightMix)))
  }

  @Test
  fun `the shadows are strong in the day of the day light`() {
    state.dayLight = true
    state.showCityTime(DAY_WEEK)

    assertThat(state.shadowLevel(true)).isGreaterThan(0.8f)
  }

  @Test
  fun `the shadows are faint in the night of the day light`() {
    state.dayLight = true
    state.showCityTime(NIGHT_WEEK)

    assertThat(state.shadowLevel(true)).isLessThan(0.3f)
  }

  @Test
  fun `there are no shadows without a GPU`() {
    assertThat(state.shadowLevel(false)).isZero()
  }
}
