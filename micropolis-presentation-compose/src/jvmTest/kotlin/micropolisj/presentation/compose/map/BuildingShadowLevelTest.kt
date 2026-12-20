package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.client.maplook.light.BuildingShadow
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val DAY_HOUR = 12
private const val DUSK_HOUR = 17
private const val NIGHT_HOUR = 23

class BuildingShadowLevelTest {
  private val state = stateAt(DAY_HOUR)

  private fun stateAt(hour: Int) =
    CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer, clockAt(hour))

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
    val state = stateAt(DUSK_HOUR)
    state.dayLight = true

    assertThat(state.shadowLevel(true))
      .isEqualTo(BuildingShadow.forMix(checkNotNull(state.dayLightMix)))
  }

  @Test
  fun `the shadows are strong in the day of the day light`() {
    state.dayLight = true

    assertThat(state.shadowLevel(true)).isGreaterThan(0.8f)
  }

  @Test
  fun `the shadows are faint in the night of the day light`() {
    val state = stateAt(NIGHT_HOUR)
    state.dayLight = true

    assertThat(state.shadowLevel(true)).isLessThan(0.3f)
  }

  @Test
  fun `there are no shadows without a GPU`() {
    assertThat(state.shadowLevel(false)).isZero()
  }
}
