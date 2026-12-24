package micropolisj.gameplay.goal;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.primitives.ImmutableIntArray;
import java.util.List;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

/** What a loaded city and a checkpoint do to the chosen goals. */
class ChosenGoalsStateTest {

  private static final GoalProgress FALLEN =
      new GoalProgress(CityGoal.RECOVERY, 0, /* reached= */ false, 10_000, /* fallen= */ true);
  private static final GoalProgress BUDGET =
      new GoalProgress(
          CityGoal.BALANCED_BUDGET, 3, /* reached= */ false, 5_000, /* fallen= */ false);

  private final ChosenGoals goals = new ChosenGoals();

  private void read(ImmutableIntArray state) {
    goals.sync(StateCursor.reading(state, StateLayout.CURRENT));
  }

  @Test
  void aCheckpointRestoresTheProgress() {
    ChosenGoals before = new ChosenGoals();
    before.restore(List.of(BUDGET, FALLEN));
    StateCursor writing = StateCursor.writing();
    before.sync(writing);
    goals.choose(CityGoal.BIG_CITY);

    read(writing.written());

    assertThat(goals.progress()).containsExactly(BUDGET, FALLEN);
  }

  @Test
  void aCheckpointWithAnUnknownGoalKeepsTheOthers() {
    read(ImmutableIntArray.of(2, 99, 0, 0, 0, 0, 5, 0, 0, 10_000, 1));

    assertThat(goals.progress()).containsExactly(FALLEN);
  }

  @Test
  void aLoadedCityReplacesTheGoals() {
    goals.choose(CityGoal.BIG_CITY);

    goals.restore(List.of(BUDGET));

    assertThat(goals.progress()).containsExactly(BUDGET);
  }

  @Test
  void aGoalListedAgainDoesNotCount() {
    goals.restore(List.of(BUDGET, GoalProgress.begin(CityGoal.BALANCED_BUDGET)));

    assertThat(goals.progress()).containsExactly(BUDGET);
  }
}
