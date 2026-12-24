package micropolisj.gameplay;

import static micropolisj.gameplay.event.MicropolisMessage.GOAL_REACHED;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.util.Random;
import micropolisj.gameplay.goal.CityGoal;
import micropolisj.gameplay.goal.GoalProgress;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The simulation judges the chosen goals once a year, after the evaluation. */
class ChosenGoalsYearTest {

  private static final int WEEKS_PER_YEAR = 48;

  private final MessageRecorder recorder = new MessageRecorder();

  private static City richTown(GameMode mode) {
    City city = TownFixture.town(4);
    city.getSettings().setMode(mode);
    city.getBudget().setTotalFunds(500_000);
    return city;
  }

  /** A city of more than 50,000 people. */
  private static City bigCity() throws IOException {
    City city = new City(new Random(4));
    try (InputStream file = ChosenGoalsYearTest.class.getResourceAsStream("haight.cty")) {
      city.getStorage().open(file);
    }
    city.getSettings().setMode(GameMode.MODERN);
    return city;
  }

  /** Simulates until as many yearly evaluations have passed. */
  private void play(City city, int years) {
    city.getCityEvents().subscribe(recorder);
    int end = (city.getSimulation().time().getCityTime() / WEEKS_PER_YEAR + years) * WEEKS_PER_YEAR;
    while (city.getSimulation().time().getCityTime() <= end) {
      city.getSimulation().step().animate();
    }
  }

  @Test
  void tellsOnceThatTheCityReachedAGoal() {
    City city = richTown(GameMode.MODERN);
    city.getSettings().getGoals().choose(CityGoal.FULL_TREASURY);

    play(city, 2);

    assertThat(recorder.getMessages()).containsOnlyOnce(GOAL_REACHED);
  }

  @Test
  void tellsOnceThatTheCityIsBig() throws IOException {
    City city = bigCity();
    city.getSettings().getGoals().choose(CityGoal.BIG_CITY);

    play(city, 2);

    assertThat(recorder.getMessages()).containsOnlyOnce(GOAL_REACHED);
  }

  @Test
  void tellsNothingWhileNoGoalIsChosen() {
    play(richTown(GameMode.MODERN), 2);

    assertThat(recorder.getMessages()).doesNotContain(GOAL_REACHED);
  }

  @Test
  void aClassicCityDoesNotTellOfAGoal() {
    City city = richTown(GameMode.CLASSIC);
    city.getSettings().getGoals().choose(CityGoal.FULL_TREASURY);

    play(city, 1);

    assertThat(recorder.getMessages()).doesNotContain(GOAL_REACHED);
  }

  @Test
  void aGoalRestsInTheClassicMode() {
    City city = richTown(GameMode.CLASSIC);
    city.getSettings().getGoals().choose(CityGoal.FULL_TREASURY);

    play(city, 1);

    assertThat(city.getSettings().getGoals().progress())
        .containsExactly(GoalProgress.begin(CityGoal.FULL_TREASURY));
  }
}
