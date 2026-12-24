package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.goal.CityGoal;
import micropolisj.gameplay.goal.GoalProgress;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

/** The chosen goals in the checkpoints of a city. */
class GoalLayoutTest {

  private final City city = TownFixture.flatCity(1);
  private final CityCheckpoints checkpoints = city.getStorage().getCheckpoints();

  @Test
  void aCheckpointFromBeforeTheGoalsRestoresACityWithoutAny() throws IOException {
    city.getSettings().getGoals().choose(CityGoal.BIG_CITY);

    checkpoints.restore(EarlierLayoutsTest.read(StateLayout.CITY_HALLS));

    assertThat(city.getSettings().getGoals().progress()).isEmpty();
  }

  @Test
  void aCheckpointKeepsTheGoals() {
    city.getSettings().getGoals().choose(CityGoal.BIG_CITY);
    CityCheckpoint checkpoint = checkpoints.capture();
    city.getSettings().getGoals().drop(CityGoal.BIG_CITY);

    checkpoints.restore(checkpoint);

    assertThat(city.getSettings().getGoals().progress())
        .containsExactly(GoalProgress.begin(CityGoal.BIG_CITY));
  }
}
