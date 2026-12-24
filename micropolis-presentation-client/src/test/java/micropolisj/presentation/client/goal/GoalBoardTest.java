package micropolisj.presentation.client.goal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.evaluation.ScenarioRun;
import micropolisj.gameplay.goal.CityGoal;
import micropolisj.gameplay.goal.GoalProgress;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GoalBoardTest {
  private final City city = new City(new Random(1));
  private final ScenarioRun scenario = city.getEvaluation().getScenario();
  private final GoalBoard board =
      new GoalBoard(city.getSettings(), scenario::getProgress, city.getCityEvents());

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.US);
  }

  @BeforeEach
  void modernCity() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private void give(CityGoal goal, int yearsMet, boolean reached) {
    city.getSettings()
        .getGoals()
        .restore(List.of(new GoalProgress(goal, yearsMet, reached, 0, /* fallen= */ false)));
  }

  @Test
  void countsTheYearsOfALongGoal() {
    give(CityGoal.BALANCED_BUDGET, 3, /* reached= */ false);

    assertThat(board.rows()).containsExactly(new GoalRow("Balanced Budget", "3 of 10 years"));
  }

  @Test
  void saysNotYetForAGoalOfOneYear() {
    give(CityGoal.BIG_CITY, 0, /* reached= */ false);

    assertThat(board.rows()).containsExactly(new GoalRow("Big City", "not yet"));
  }

  @Test
  void saysThatAGoalIsReached() {
    give(CityGoal.BALANCED_BUDGET, 10, /* reached= */ true);

    assertThat(board.rows()).containsExactly(new GoalRow("Balanced Budget", "reached"));
  }

  @Test
  void showsNothingWithoutAChosenGoal() {
    assertThat(board.rows()).isEmpty();
  }

  @Test
  void showsNothingInTheClassicMode() {
    give(CityGoal.BIG_CITY, 0, /* reached= */ false);
    city.getSettings().setMode(GameMode.CLASSIC);

    assertThat(board.rows()).isEmpty();
  }

  @Test
  void showsNothingWhileAScenarioRuns() {
    give(CityGoal.BIG_CITY, 0, /* reached= */ false);
    scenario.setProgress(Scenario.DULLSVILLE.start());

    assertThat(board.rows()).isEmpty();
  }

  @Test
  void showsTheGoalsAgainOnceTheScenarioIsJudged() {
    give(CityGoal.BIG_CITY, 0, /* reached= */ false);
    scenario.setProgress(Scenario.DULLSVILLE.start().withDeadlineWeeks(0));

    assertThat(board.rows()).hasSize(1);
  }
}
