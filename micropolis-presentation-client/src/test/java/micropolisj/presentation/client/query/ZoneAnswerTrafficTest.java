package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.gameplay.view.TrafficCourse;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The line of the card about the traffic on a road. */
class ZoneAnswerTrafficTest {
  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static ZoneAnswer answer(int traffic) {
    return answer(traffic, TrafficCourse.STEADY);
  }

  private static ZoneAnswer answer(int traffic, TrafficCourse course) {
    ZoneStatus zone = new ZoneStatus();
    zone.setBuilding(7);
    zone.setPopDensity(1);
    zone.setLandValue(5);
    zone.setCrimeLevel(9);
    zone.setPollution(13);
    zone.setGrowthRate(18);
    zone.setTraffic(traffic);
    zone.setTrafficCourse(course);
    return ZoneAnswer.forZone(4, 5, zone, GameOptions.defaults());
  }

  @ParameterizedTest
  @CsvSource({"1, None", "2, Light", "3, Heavy", "4, Jammed"})
  void writesTheTrafficInWords(int traffic, String words) {
    assertThat(answer(traffic).levels())
        .last()
        .isEqualTo(new ZoneLevel("Traffic", words, traffic, /* worseWhenHigher= */ true));
  }

  @Test
  void leavesOutTheTrafficWhereNoneIsRated() {
    assertThat(answer(0).levels()).extracting(ZoneLevel::label).doesNotContain("Traffic");
  }

  @ParameterizedTest
  @CsvSource({"RISING, 3, 'Heavy, rising'", "EASING, 2, 'Light, easing'"})
  void addsTheCourseOfTheTraffic(TrafficCourse course, int traffic, String words) {
    assertThat(answer(traffic, course).levels().getLast().value()).isEqualTo(words);
  }

  @Test
  void addsNothingWhereTheTrafficIsSteady() {
    assertThat(answer(3, TrafficCourse.STEADY).levels().getLast().value()).isEqualTo("Heavy");
  }

  @Test
  void readsTheCourseToAScreenReader() {
    assertThat(answer(4, TrafficCourse.RISING).spoken()).endsWith("Traffic: Jammed, rising");
  }

  @Test
  void readsTheTrafficToAScreenReader() {
    assertThat(answer(3).spoken()).endsWith("Growth: Stable, Traffic: Heavy");
  }
}
