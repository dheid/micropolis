package micropolisj.presentation.compose.map

import java.time.LocalTime
import java.util.Random
import micropolisj.foundation.timing.ScheduledTask
import micropolisj.foundation.timing.Scheduler
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.light.DayLight
import micropolisj.presentation.client.maplook.light.DayLightSteps
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val NOON = 12
private const val NIGHT = 23

/** The light of the map follows the local time of the computer, not the time of the city. */
class CityMapDayLightTest {
  private val timers = CountingTimers()

  private fun stateAt(hour: Int): CityMapState =
    CityMapState(City(Random(1)).mapSource, TILE, timers, clockAt(hour))

  private fun mixAt(hour: Int) =
    DayLight.mixAt(DayLightSteps.partOfStep(DayLightSteps.stepOf(LocalTime.of(hour, 0))))

  @Test
  fun `the light is off at first and shows no mix`() {
    assertThat(stateAt(NIGHT).dayLightMix).isNull()
  }

  @Test
  fun `the mix is that of the local time at once when the light goes on`() {
    val state = stateAt(NIGHT)

    state.dayLight = true

    assertThat(state.dayLightMix).isEqualTo(mixAt(NIGHT))
  }

  @Test
  fun `the date of the city changes nothing of the light`() {
    val state = stateAt(NIGHT)
    state.dayLight = true

    state.showDate()

    assertThat(state.dayLightMix).isEqualTo(mixAt(NIGHT))
  }

  @Test
  fun `the light does not rebuild the atlas of the map`() {
    val state = stateAt(NIGHT)

    state.dayLight = true

    assertThat(state.tint).isSameAs(TileTints.none())
  }

  @Test
  fun `switching the light off takes the mix away`() {
    val state = stateAt(NIGHT)
    state.dayLight = true

    state.dayLight = false

    assertThat(state.dayLightMix).isNull()
  }

  @Test
  fun `switching the light on again shows the mix again`() {
    val state = stateAt(NIGHT)
    state.dayLight = true
    state.dayLight = false

    state.dayLight = true

    assertThat(state.dayLightMix).isEqualTo(mixAt(NIGHT))
  }

  @Test
  fun `it is night at night`() {
    val state = stateAt(NIGHT)
    state.dayLight = true

    assertThat(state.isNight(gpu = true)).isTrue()
  }

  @Test
  fun `it is no night at noon`() {
    val state = stateAt(NOON)
    state.dayLight = true

    assertThat(state.isNight(gpu = true)).isFalse()
  }

  @Test
  fun `the night tint still means night with the light off`() {
    val state = stateAt(NOON)
    state.tint = NightTint.night()

    assertThat(state.isNight(gpu = true)).isTrue()
  }

  @Test
  fun `without a GPU the light is left out and so is its night`() {
    val state = stateAt(NIGHT)
    state.dayLight = true

    assertThat(state.isNight(gpu = false)).isFalse()
  }

  @Test
  fun `the light asks for one wake-up for the next step`() {
    stateAt(NOON).dayLight = true

    assertThat(timers.running).isEqualTo(1)
  }

  @Test
  fun `no wake-up runs while the light is off`() {
    stateAt(NOON)

    assertThat(timers.running).isZero()
  }

  @Test
  fun `no wake-up runs while nobody watches the map`() {
    val state = stateAt(NOON)
    state.dayLight = true

    state.showWatched(false)

    assertThat(timers.running).isZero()
  }

  @Test
  fun `the wake-up comes back when somebody watches again`() {
    val state = stateAt(NOON)
    state.dayLight = true
    state.showWatched(false)

    state.showWatched(true)

    assertThat(timers.running).isEqualTo(1)
  }

  @Test
  fun `the state uses the system clock when none is given`() {
    val state = CityMapState(City(Random(1)).mapSource, TILE, timers)
    state.dayLight = true

    assertThat(state.dayLightMix).isNotNull()
  }
}

/** Counts the timers that run, never fires one. */
private class CountingTimers : Scheduler {
  var running = 0
    private set

  override fun repeat(delayMillis: Int, action: Runnable): ScheduledTask {
    running++
    return ScheduledTask { running-- }
  }
}
