package micropolisj.presentation.client.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.goal.CityGoal;
import micropolisj.gameplay.goal.GoalProgress;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import org.junit.jupiter.api.Test;

/** What the check boxes of the goals dialog do to the city. */
class GoalActionsTest {
  private final City city = new City(new Random(1));
  private final UnsavedChanges changes = new UnsavedChanges();
  private final ModeActions actions = new ModeActions(city::getSettings, changes);

  @Test
  void checkingAGoalGivesItToTheCity() {
    actions.switchGoal(CityGoal.BIG_CITY, /* chosen= */ true);

    assertThat(city.getSettings().getGoals().progress())
        .containsExactly(GoalProgress.begin(CityGoal.BIG_CITY));
  }

  @Test
  void uncheckingAGoalTakesItAway() {
    city.getSettings().getGoals().choose(CityGoal.BIG_CITY);
    actions.switchGoal(CityGoal.BIG_CITY, /* chosen= */ false);

    assertThat(city.getSettings().getGoals().progress()).isEmpty();
  }

  @Test
  void aChoiceNeedsSaving() {
    actions.switchGoal(CityGoal.BIG_CITY, /* chosen= */ true);

    assertThat(changes.isDirty()).isTrue();
  }
}
