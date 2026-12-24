package micropolisj.presentation.compose.status

import micropolisj.foundation.timing.WindDirection
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The arrow of the wind points north and is turned to where the wind blows. */
class WindArrowTest {
  @Test
  fun turnsToTheRightFromNorth() {
    val clockwise =
      listOf(WindDirection.NORTH, WindDirection.EAST, WindDirection.SOUTH, WindDirection.WEST)

    assertThat(clockwise.map(::quarterTurns)).containsExactly(0, 1, 2, 3)
  }
}
