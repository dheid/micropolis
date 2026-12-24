package micropolisj.gameplay.goal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** The goals the player chooses and drops, and what a year does to them. */
class ChosenGoalsTest {

  private static final CityYear BIG = CityYears.people(50_000);

  private final AtomicInteger changes = new AtomicInteger();
  private final ChosenGoals goals = new ChosenGoals();

  @Test
  void theProgressComesInTheOrderOfTheGoals() {
    goals.choose(CityGoal.RECOVERY);
    goals.choose(CityGoal.BIG_CITY);

    assertThat(goals.progress())
        .containsExactly(
            GoalProgress.begin(CityGoal.BIG_CITY), GoalProgress.begin(CityGoal.RECOVERY));
  }

  @Test
  void aChosenGoalKeepsItsProgressWhenItIsChosenAgain() {
    goals.choose(CityGoal.BALANCED_BUDGET);
    goals.judge(BIG);

    goals.choose(CityGoal.BALANCED_BUDGET);

    assertThat(goals.progress()).extracting(GoalProgress::yearsMet).containsExactly(1);
  }

  @Test
  void aDroppedGoalForgetsItsProgress() {
    goals.choose(CityGoal.BALANCED_BUDGET);
    goals.judge(BIG);
    goals.drop(CityGoal.BALANCED_BUDGET);

    goals.choose(CityGoal.BALANCED_BUDGET);

    assertThat(goals.progress()).containsExactly(GoalProgress.begin(CityGoal.BALANCED_BUDGET));
  }

  @Test
  void aGoalIsReachedInOneYearOnly() {
    goals.choose(CityGoal.BIG_CITY);
    goals.choose(CityGoal.BALANCED_BUDGET);

    assertThat(List.of(goals.judge(BIG), goals.judge(BIG)))
        .containsExactly(List.of(CityGoal.BIG_CITY), List.of());
  }

  @Test
  void tellsOfEachChoiceAndOfProgress() {
    goals.subscribe(changes::incrementAndGet);
    goals.choose(CityGoal.BIG_CITY);
    goals.judge(BIG);
    goals.drop(CityGoal.BIG_CITY);

    assertThat(changes).hasValue(3);
  }

  @Test
  void staysSilentWhileNothingChanges() {
    goals.subscribe(changes::incrementAndGet);
    goals.judge(BIG);
    goals.drop(CityGoal.BIG_CITY);

    assertThat(changes).hasValue(0);
  }

  @Test
  void staysSilentAfterTheListenerLeft() {
    goals.subscribe(changes::incrementAndGet).run();

    goals.choose(CityGoal.BIG_CITY);

    assertThat(changes).hasValue(0);
  }
}
