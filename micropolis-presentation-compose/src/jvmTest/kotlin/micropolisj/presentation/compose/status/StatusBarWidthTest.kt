package micropolisj.presentation.compose.status

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val NARROW_WIDTH = 800

class StatusBarWidthTest {
  // a window of 1600 pixels at an interface size of 200 %
  @Test
  fun aNarrowBarShowsDateFundsPopulationAndDemandWholeInEveryLanguage() {
    val whole = populations(LANGUAGES, Bar(AMPLE_WIDTH, cityName = ""))

    assertThat(
        widths(LANGUAGES, Bar(NARROW_WIDTH, cityName = "")).map { it.population to it.demand }
      )
      .isEqualTo(whole.map { it to DEMAND_WIDTH.value })
  }

  @Test
  fun everyLanguageLeavesRoomForAllValues() {
    assertThat(populations(LANGUAGES, Bar(STATUS_BAR_WIDTH)))
      .isEqualTo(populations(LANGUAGES, Bar(AMPLE_WIDTH)))
  }

  @Test
  fun theProgressToTheNextClassLeavesRoomForAllValues() {
    assertThat(populations(LANGUAGES, Bar(STATUS_BAR_WIDTH, progress = PROGRESS)))
      .isEqualTo(populations(LANGUAGES, Bar(AMPLE_WIDTH)))
  }

  // as wider fonts do, a long name leaves less room than the bar has
  @Test
  fun aLongNameGivesWayToTheValues() {
    val german = listOf("de")

    assertThat(populations(german, Bar(STATUS_BAR_WIDTH, "Llanfairpwllgwyngyll upon Micropolis")))
      .isEqualTo(populations(german, Bar(AMPLE_WIDTH)))
  }

  @Test
  fun aNarrowBarCutsValuesAndKeepsTheSpeeds() {
    assertThat(widths(listOf("en"), Bar(NARROW_WIDTH)).single().speed).isEqualTo(38f)
  }
}
