package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.evaluation.CityProblem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The problems of the city of the pollution and traffic lesson, at the start and left alone. */
class SmogLessonTest {
  private static final int LESSON_WEEKS = 96;

  private final City city = new PlayedLesson(SmogLesson.PREPARED, 1).getCity();

  @Test
  void hasSmokeAtTheHomes() {
    assertThat(CityNumbers.atHomes(city, city.getMapSource().overlays().pollution()))
        .isGreaterThan(28);
  }

  @Test
  void namesPollutionAndTrafficInItsEvaluation() {
    assertThat(CityNumbers.problems(city)).contains(CityProblem.POLLUTION, CityProblem.TRAFFIC);
  }

  @ParameterizedTest
  @ValueSource(longs = {1, 2, 3, 4})
  void keepsItsSmokeWhenLeftAlone(long seed) {
    City idle = leftAlone(seed).getCity();

    assertThat(CityNumbers.atHomes(idle, idle.getMapSource().overlays().pollution()))
        .isGreaterThan(25);
  }

  @ParameterizedTest
  @ValueSource(longs = {1, 2, 3, 4})
  void keepsItsTrafficWhenLeftAlone(long seed) {
    PlayedLesson idle = leftAlone(seed);
    double most = 0;
    for (int week = 0; week < 24; week++) {
      idle.run(1);
      most = Math.max(most, CityNumbers.trafficBetween(idle.getCity()));
    }

    assertThat(most).isGreaterThan(60);
  }

  @ParameterizedTest
  @ValueSource(longs = {1, 2, 3, 4})
  void keepsItsPeopleWhenLeftAlone(long seed) {
    int before = new PlayedLesson(SmogLesson.PREPARED, seed).getCity().getPopulation().getAsInt();

    City idle = leftAlone(seed).getCity();

    assertThat(idle.getPopulation().getAsInt()).isGreaterThan(before / 2);
  }

  private static PlayedLesson leftAlone(long seed) {
    PlayedLesson idle = new PlayedLesson(SmogLesson.PREPARED, seed);
    idle.run(LESSON_WEEKS);
    return idle;
  }
}
