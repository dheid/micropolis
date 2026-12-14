package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.setting.GameLevel;
import micropolisj.engine.setting.Speed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The settings a player changes while a city runs. */
class CityControlsTest {

  @ParameterizedTest
  @ValueSource(ints = {GameLevel.MIN_LEVEL, 1, GameLevel.MAX_LEVEL})
  void cityRunsOnEveryLevelAtFastSpeed(int level) {
    Micropolis city = TestTown.town(7);
    city.getSettings().setGameLevel(level);
    city.getSettings().setSpeed(Speed.FAST);

    TestTown.tick(city, 2000);

    assertThat(city.getSettings().getOptions())
        .extracting(CityOptions::gameLevel, CityOptions::simSpeed)
        .containsExactly(level, Speed.FAST);
  }

  @Test
  void autoBulldozeToggles() {
    Micropolis city = TestTown.town(8);
    boolean before = city.getSettings().getOptions().autoBulldoze();

    city.getSettings().toggleAutoBulldoze();

    assertThat(city.getSettings().getOptions().autoBulldoze()).isNotEqualTo(before);
  }

  @Test
  void autoBudgetToggles() {
    Micropolis city = TestTown.town(8);
    boolean before = city.getSettings().getOptions().autoBudget();

    city.getSettings().toggleAutoBudget();

    assertThat(city.getSettings().getOptions().autoBudget()).isNotEqualTo(before);
  }

  @Test
  void autoGoToggles() {
    Micropolis city = TestTown.town(8);

    city.getSettings().toggleAutoGo();

    assertThat(city.getSettings().getOptions().autoGo()).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1})
  void startingFundsDecreaseWithDifficulty(int level) {
    assertThat(GameLevel.getStartingFunds(level))
        .isGreaterThan(GameLevel.getStartingFunds(level + 1));
  }

  @Test
  void thereAreThreeLevels() {
    assertThat(GameLevel.isValid(3)).isFalse();
  }
}
