package micropolisj.presentation.client.goal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.City;
import micropolisj.gameplay.goal.CityGoal;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** When a view of the goals has to read them again. */
class GoalBoardListenerTest {
  private final City city = new City(new Random(1));
  private final GoalBoard board =
      new GoalBoard(city.getSettings(), Optional::empty, city.getCityEvents());
  private final AtomicInteger calls = new AtomicInteger();

  @Test
  void tellsAboutAChoice() {
    board.subscribe(calls::incrementAndGet);
    city.getSettings().getGoals().choose(CityGoal.BIG_CITY);

    assertThat(calls).hasPositiveValue();
  }

  @Test
  void tellsAboutAnotherMode() {
    board.subscribe(calls::incrementAndGet);
    city.getSettings().setMode(GameMode.MODERN);

    assertThat(calls).hasPositiveValue();
  }

  @Test
  void fallsSilentAfterTheUndo() {
    board.subscribe(calls::incrementAndGet).run();
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().getGoals().choose(CityGoal.BIG_CITY);

    assertThat(calls).hasValue(0);
  }
}
