package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.evaluation.CityProblem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The problem of the city of the safety lesson, at the start and when it is left alone. */
class SafetyLessonTest {
  private static final int LESSON_WEEKS = 96;

  private final City city = new PlayedLesson(SafetyLesson.PREPARED, 1).getCity();

  @Test
  void hasCrimeAtTheHomes() {
    assertThat(CityNumbers.atHomes(city, city.getMapSource().overlays().crime())).isGreaterThan(70);
  }

  @Test
  void leavesMostHomesWithoutFireCover() {
    assertThat(CityNumbers.homesWithFireCover(city)).isLessThan(CityNumbers.homes(city).size() / 2);
  }

  @Test
  void namesCrimeInItsEvaluation() {
    assertThat(CityNumbers.problems(city)).contains(CityProblem.CRIME);
  }

  @ParameterizedTest
  @ValueSource(longs = {1, 2, 3, 4, 5, 6, 7, 8})
  void keepsItsCrimeWhenLeftAlone(long seed) {
    City idle = leftAlone(seed).getCity();

    // crime swings with how full the homes are; over 30 seeds it stayed above 59 after two years
    assertThat(CityNumbers.atHomes(idle, idle.getMapSource().overlays().crime())).isGreaterThan(55);
  }

  @ParameterizedTest
  @ValueSource(longs = {1, 2, 3, 4, 5, 6, 7, 8})
  void keepsItsFireRiskWhenLeftAlone(long seed) {
    City idle = leftAlone(seed).getCity();

    assertThat(CityNumbers.homesWithFireCover(idle)).isLessThan(CityNumbers.homes(idle).size());
  }

  @ParameterizedTest
  @ValueSource(longs = {1, 2, 3, 4, 5, 6, 7, 8})
  void keepsItsPeopleWhenLeftAlone(long seed) {
    int before = new PlayedLesson(SafetyLesson.PREPARED, seed).getCity().getPopulation().getAsInt();

    City idle = leftAlone(seed).getCity();

    assertThat(idle.getPopulation().getAsInt()).isGreaterThan(before / 2);
  }

  private static PlayedLesson leftAlone(long seed) {
    PlayedLesson idle = new PlayedLesson(SafetyLesson.PREPARED, seed);
    idle.run(LESSON_WEEKS);
    return idle;
  }
}
