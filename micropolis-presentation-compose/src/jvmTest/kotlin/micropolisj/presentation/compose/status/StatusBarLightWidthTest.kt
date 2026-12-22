package micropolisj.presentation.compose.status

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val LIGHT_WIDTH = 1200
private const val LIGHT_BESIDE_NOTE_WIDTH = 1390
private const val LIGHT_BESIDE_PROGRESS_WIDTH = 1375
private const val LIGHT_BESIDE_BOTH_WIDTH = 1565

/** Where the segments for the light fit into the bar: they give way to all else. */
class StatusBarLightWidthTest {
  private fun lightShows(bar: Bar): Boolean = widths(listOf("de"), bar).single().light

  private fun whole(bar: Bar): List<Triple<Boolean, Float, Float>> =
    widths(LANGUAGES, bar).map { Triple(it.light, it.population, it.demand) }

  private fun wholeWithLight(): List<Triple<Boolean, Float, Float>> =
    populations(LANGUAGES, Bar(AMPLE_WIDTH)).map { Triple(true, it, DEMAND_WIDTH.value) }

  @Test
  fun theLightLeavesRoomForAllValuesInEveryLanguage() {
    assertThat(whole(Bar(LIGHT_WIDTH, light = true))).isEqualTo(wholeWithLight())
  }

  @Test
  fun aLongNameGivesWayToTheValuesBesideTheLight() {
    val german = listOf("de")
    val name = "Llanfairpwllgwyngyll upon Micropolis"

    assertThat(populations(german, Bar(STATUS_BAR_WIDTH, name, light = true)))
      .isEqualTo(populations(german, Bar(AMPLE_WIDTH)))
  }

  @Test
  fun theNoteAndTheLightLeaveRoomForAllValuesAndTheDemand() {
    assertThat(whole(Bar(LIGHT_BESIDE_NOTE_WIDTH, light = true, batterySaving = true)))
      .isEqualTo(wholeWithLight())
  }

  @Test
  fun theLightGivesWayToTheBatteryNote() {
    assertThat(lightShows(Bar(LIGHT_BESIDE_NOTE_WIDTH - 1, light = true, batterySaving = true)))
      .isFalse()
  }

  @Test
  fun theProgressStaysAtTheUsualWidthBesideTheLight() {
    val bar = Bar(STATUS_BAR_WIDTH, progress = PROGRESS, light = true)

    assertThat(widths(listOf("de"), bar).single().progress).isTrue()
  }

  @Test
  fun theLightGivesWayToTheProgress() {
    val bar = Bar(LIGHT_BESIDE_PROGRESS_WIDTH - 1, progress = PROGRESS, light = true)

    assertThat(lightShows(bar)).isFalse()
  }

  @Test
  fun theLightAndTheProgressLeaveRoomForAllValuesAndTheDemand() {
    assertThat(whole(Bar(LIGHT_BESIDE_PROGRESS_WIDTH, progress = PROGRESS, light = true)))
      .isEqualTo(wholeWithLight())
  }

  @Test
  fun theLightTheNoteAndTheProgressLeaveRoomForAllValuesAndTheDemand() {
    val bar = Bar(LIGHT_BESIDE_BOTH_WIDTH, progress = PROGRESS, light = true, batterySaving = true)

    assertThat(whole(bar)).isEqualTo(wholeWithLight())
  }
}
