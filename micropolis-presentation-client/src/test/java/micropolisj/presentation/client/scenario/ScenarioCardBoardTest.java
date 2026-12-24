package micropolisj.presentation.client.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.scenario.CityStanding;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.scenario.ScenarioProgress;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** When the side panel shows the card of the scenario, and when it reads it again. */
class ScenarioCardBoardTest {
  private final HeldListeners events = new HeldListeners();
  private final ScenarioCardDisplay display = new ScenarioCardDisplay();
  private final AtomicInteger calls = new AtomicInteger();
  private GameMode mode = GameMode.MODERN;
  private Optional<ScenarioProgress> scenario = Optional.of(Scenario.DETROIT.start());
  private final ScenarioCardBoard board =
      new ScenarioCardBoard(
          new ScenarioCardModel(
              () -> scenario, () -> new CityStanding(2, 400, 10, 120), () -> 30_000, events),
          () -> mode,
          display);

  @Test
  void showsTheCardInTheModernMode() {
    assertThat(board.row()).isPresent();
  }

  @Test
  void showsNoCardInTheClassicMode() {
    mode = GameMode.CLASSIC;

    assertThat(board.row()).isEmpty();
  }

  @Test
  void showsTheCardInTheClassicModeWhileThePlayerWantsTheGoal() {
    mode = GameMode.CLASSIC;
    display.showInClassic(true);

    assertThat(board.row()).isPresent();
  }

  @Test
  void showsNoCardInFreePlay() {
    scenario = Optional.empty();

    assertThat(board.row()).isEmpty();
  }

  @Test
  void tellsAboutTheCity() {
    board.subscribe(calls::incrementAndGet);
    events.all().forEach(CityListener::censusChanged);

    assertThat(calls).hasValue(1);
  }

  @Test
  void tellsAboutTheSwitchOfThePlayer() {
    board.subscribe(calls::incrementAndGet);
    display.showInClassic(true);

    assertThat(calls).hasValue(1);
  }

  @Test
  void fallsSilentAfterTheUndo() {
    board.subscribe(calls::incrementAndGet).run();
    calls.set(0);
    display.toggleFold();
    events.all().forEach(CityListener::censusChanged);

    assertThat(calls).hasValue(0);
  }
}
