package micropolisj.presentation.compose.status

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The wind takes its place in the bar without cutting a value. */
class StatusBarWindWidthTest {
  private fun parts(bar: Bar) =
    widths(LANGUAGES, bar).map { Triple(it.population, it.demand, it.speed) }

  private fun whole(bar: Bar) = assertThat(parts(bar)).isEqualTo(parts(Bar(AMPLE_WIDTH)))

  @Test
  fun theArrowLeavesRoomAtTheUsualWidth() {
    whole(Bar(STATUS_BAR_WIDTH, wind = true))
  }

  @Test
  fun theArrowLeavesRoomBesideTheProgress() {
    whole(Bar(STATUS_BAR_WIDTH, progress = PROGRESS, wind = true))
  }

  @Test
  fun theArrowLeavesRoomBesideTheLight() {
    whole(Bar(1200, light = true, wind = true))
  }

  @Test
  fun theArrowLeavesRoomBesideTheLightAndTheNote() {
    whole(Bar(1390, light = true, batterySaving = true, wind = true))
  }

  @Test
  fun theArrowLeavesRoomBesideTheLightAndTheProgress() {
    whole(Bar(1375, progress = PROGRESS, light = true, wind = true))
  }

  @Test
  fun theWordsLeaveRoomBesideEverything() {
    whole(Bar(1745, progress = PROGRESS, light = true, batterySaving = true, wind = true))
  }

  @Test
  fun theWordsLeaveRoomBesideTheLight() {
    whole(Bar(1380, light = true, wind = true))
  }

  @Test
  fun theArrowTakesNothingFromTheValuesOfANarrowBar() {
    val bar = Bar(800, cityName = "")

    assertThat(parts(bar.copy(wind = true))).isEqualTo(parts(bar))
  }
}
