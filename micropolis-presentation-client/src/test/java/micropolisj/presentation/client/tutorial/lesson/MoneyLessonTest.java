package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The problem of the city of the money lesson, at the start and when it is left alone. */
class MoneyLessonTest {
  private static final int LESSON_WEEKS = 96;

  private final PlayedLesson lesson = new PlayedLesson(MoneyLesson.PREPARED, 1);
  private final City city = lesson.getCity();

  @Test
  void spendsMoreThanItsTaxesBringIn() {
    assertThat(CityNumbers.yearlyBalance(city)).isLessThan(-50);
  }

  @Test
  void closedTheLastYearWithALoss() {
    assertThat(city.getBudget().getCashFlow()).isNegative();
  }

  @Test
  void runsAtNormalSpeed() {
    assertThat(city.getSettings().getOptions().simSpeed()).isEqualTo(Speed.NORMAL);
  }

  @Test
  void leavesTheSecondStepOpen() {
    lesson.skipTo("balance");

    assertThat(lesson.isDone()).isFalse();
  }

  @ParameterizedTest
  @ValueSource(longs = {1, 2, 3, 4})
  void keepsLosingMoneyWhenLeftAlone(long seed) {
    PlayedLesson idle = new PlayedLesson(MoneyLesson.PREPARED, seed);

    idle.run(LESSON_WEEKS);

    assertThat(CityNumbers.yearlyBalance(idle.getCity())).isNegative();
  }

  @ParameterizedTest
  @ValueSource(longs = {1, 2, 3, 4})
  void doesNotRunOutOfMoneyWhenLeftAlone(long seed) {
    PlayedLesson idle = new PlayedLesson(MoneyLesson.PREPARED, seed);

    idle.run(LESSON_WEEKS);

    assertThat(idle.getCity().getBudget().getTotalFunds()).isPositive();
  }

  @ParameterizedTest
  @ValueSource(longs = {1, 2, 3, 4})
  void keepsItsPeopleWhenLeftAlone(long seed) {
    PlayedLesson idle = new PlayedLesson(MoneyLesson.PREPARED, seed);
    int before = idle.getCity().getPopulation().getAsInt();

    idle.run(LESSON_WEEKS);

    assertThat(idle.getCity().getPopulation().getAsInt()).isGreaterThan(before * 3 / 4);
  }
}
