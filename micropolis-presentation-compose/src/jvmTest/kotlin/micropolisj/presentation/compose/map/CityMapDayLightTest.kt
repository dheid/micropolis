package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.light.DayLight
import micropolisj.presentation.client.maplook.light.LightMix
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val DAY_WEEK = 1
private const val NIGHT_WEEK = 3

class CityMapDayLightTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)

  /** The lights the state shows while the city time runs through [weeks] weeks. */
  private fun lightsOver(weeks: Int): List<LightMix?> {
    val shown = mutableListOf(state.dayLightMix)
    for (week in 0 until weeks) {
      state.showCityTime(week)
      if (state.dayLightMix != shown.last()) {
        shown += state.dayLightMix
      }
    }
    return shown
  }

  @Test
  fun `the light is off at first and shows no mix`() {
    state.showCityTime(DAY_WEEK)

    assertThat(state.dayLightMix).isNull()
  }

  @Test
  fun `the mix follows the city time while the light is on`() {
    state.dayLight = true

    state.showCityTime(NIGHT_WEEK)

    assertThat(state.dayLightMix).isEqualTo(DayLight.mixAt(DayLight.partOfDay(NIGHT_WEEK)))
  }

  @Test
  fun `the light does not rebuild the atlas of the map`() {
    state.dayLight = true

    state.showCityTime(NIGHT_WEEK)

    assertThat(state.tint).isSameAs(TileTints.none())
  }

  @Test
  fun `a day changes the light at most as often as it has steps`() {
    state.dayLight = true

    assertThat(lightsOver(DayLight.WEEKS_PER_DAY).size - 1)
      .isLessThanOrEqualTo(DayLight.DAY_LIGHT_STEPS)
  }

  @Test
  fun `a date that stands still keeps the mix`() {
    state.dayLight = true
    state.showCityTime(DAY_WEEK)
    val shown = state.dayLightMix

    state.showCityTime(DAY_WEEK)

    assertThat(state.dayLightMix).isSameAs(shown)
  }

  @Test
  fun `switching the light off takes the mix away`() {
    state.dayLight = true
    state.showCityTime(NIGHT_WEEK)

    state.dayLight = false

    assertThat(state.dayLightMix).isNull()
  }

  @Test
  fun `switching the light on shows the time the map already knows`() {
    state.showCityTime(NIGHT_WEEK)

    state.dayLight = true

    assertThat(state.dayLightMix).isNotNull()
  }

  @Test
  fun `it is night in the dark part of the day`() {
    state.dayLight = true
    state.showCityTime(NIGHT_WEEK)

    assertThat(state.isNight(gpu = true)).isTrue()
  }

  @Test
  fun `it is no night in the light part of the day`() {
    state.dayLight = true
    state.showCityTime(DAY_WEEK)

    assertThat(state.isNight(gpu = true)).isFalse()
  }

  @Test
  fun `the night tint still means night with the light off`() {
    state.tint = NightTint.night()

    assertThat(state.isNight(gpu = true)).isTrue()
  }

  @Test
  fun `without a GPU the light is left out and so is its night`() {
    state.dayLight = true
    state.showCityTime(NIGHT_WEEK)

    assertThat(state.isNight(gpu = false)).isFalse()
  }
}
