package micropolisj.presentation.compose.highscore

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 100

/** Where the list of the results scrolls to for the marked row. */
class HighscoreScrollTest {
  @Test
  fun staysWhereTheMarkedRowIsInSight() {
    assertThat(scrolledTo(40..60, now = 30, VIEW)).isEqualTo(30)
  }

  @Test
  fun goesUpOnlyAsFarAsTheRowAbove() {
    assertThat(scrolledTo(40..60, now = 60, VIEW)).isEqualTo(40)
  }

  @Test
  fun goesDownOnlyAsFarAsTheRowBelow() {
    assertThat(scrolledTo(200..220, now = 100, VIEW)).isEqualTo(120)
  }

  @Test
  fun bringsAFarRowIntoTheMiddle() {
    assertThat(scrolledTo(400..420, now = 0, VIEW)).isEqualTo(360)
  }

  @Test
  fun startsAtTheTopForAFarRowNearTheTop() {
    assertThat(scrolledTo(20..40, now = 300, VIEW)).isEqualTo(0)
  }

  @Test
  fun opensWithTheMarkedRowInTheMiddle() {
    assertThat(scrolledTo(100..120, now = null, VIEW)).isEqualTo(60)
  }
}
