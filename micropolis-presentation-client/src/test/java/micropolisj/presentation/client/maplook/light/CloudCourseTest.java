package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import micropolisj.foundation.timing.WindDirection;
import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Test;

class CloudCourseTest {
  private static final int MINUTE = 60_000;
  // the clock of the clouds ticks four times a second
  private static final int TICK = 250;
  private static final Offset<Float> EXACT = within(1e-4f);

  private final CloudCourse course = new CloudCourse();

  @Test
  void driftsWithTheWind() {
    course.follow(MINUTE, WindDirection.EAST);

    assertThat(course.getShiftX()).isCloseTo(6f, EXACT);
  }

  @Test
  void changesItsCourseWhenTheMonthTurnsAndKeepsItsPlace() {
    course.follow(MINUTE, WindDirection.EAST);

    course.follow(MINUTE + TICK, WindDirection.NORTH);

    assertThat(new float[] {course.getShiftX(), course.getShiftY()})
        .containsExactly(
            new float[] {6f, CloudDrift.PATTERN_TILES - CloudDrift.offsetTiles(TICK)}, EXACT);
  }

  @Test
  void staysWhereItIsWhenTheSameFrameIsDrawnAgain() {
    course.follow(TICK, WindDirection.EAST);

    course.follow(TICK, WindDirection.EAST);

    assertThat(course.getShiftX()).isCloseTo(CloudDrift.offsetTiles(TICK), EXACT);
  }

  @Test
  void driftsOnWhenTheClockComesRound() {
    course.follow(MINUTE, WindDirection.EAST);
    course.follow(CloudDrift.PERIOD_MILLIS - TICK, WindDirection.EAST);
    float before = course.getShiftX();

    course.follow(TICK, WindDirection.EAST);

    assertThat(course.getShiftX() - before).isCloseTo(2 * CloudDrift.offsetTiles(TICK), EXACT);
  }

  @Test
  void keepsItsPlaceWhenTheClockStartsAgain() {
    course.follow(MINUTE, WindDirection.EAST);

    course.follow(0, WindDirection.EAST);

    assertThat(course.getShiftX()).isCloseTo(6f, EXACT);
  }

  @Test
  void comesRoundAfterOnePatternSoThatTheNumbersStaySmall() {
    for (int minute = 1; minute <= 22; minute++) {
      course.follow(minute * MINUTE, WindDirection.EAST);
    }

    assertThat(course.getShiftX()).isCloseTo(22 * 6f - CloudDrift.PATTERN_TILES, EXACT);
  }
}
