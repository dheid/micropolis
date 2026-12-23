package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The level of the music while the game is paused: only a pause of the player lowers it. */
class MusicPlayerPauseTest {
  private static final String HALF = "soften 0.5";
  private static final String FULL = "soften 1.0";

  private final MusicStage stage = MusicStage.beforeTheStart("start", "village-day");

  @Test
  void staysAtFullLevelWhenTheGameBeginsWithAPausedCity() {
    stage.openStartDialog();
    run();
    stage.beginGame(GameMode.MODERN);

    pause();

    assertThat(levels()).isEmpty();
  }

  @Test
  void staysAtFullLevelWhenAPausedCityIsContinued() {
    stage.beginGame(GameMode.MODERN);
    stage.getMusic().begin(/* cityContinued= */ true);

    pause();

    assertThat(levels()).isEmpty();
  }

  @Test
  void isLoweredOnceTheCityHasRunAndIsPaused() {
    stage.beginGame(GameMode.MODERN);
    pause();
    run();

    pause();

    assertThat(levels()).containsExactly(HALF);
  }

  @Test
  void returnsToFullLevelWhenTheCityRunsAgain() {
    stage.beginGame(GameMode.MODERN);
    run();
    pause();

    run();

    assertThat(levels()).containsExactly(HALF, FULL);
  }

  @Test
  void returnsToFullLevelWhenAPausedCityReplacesTheOneThePlayerPaused() {
    stage.beginGame(GameMode.MODERN);
    run();
    pause();
    stage.beginGame(GameMode.MODERN);

    pause();

    assertThat(levels()).containsExactly(HALF, FULL);
  }

  private void run() {
    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ false);
  }

  private void pause() {
    stage.getMusic().follow(/* paused= */ true, /* waitingOutOfSight= */ false);
  }

  private List<String> levels() {
    return stage.getOutput().getCalls().stream().filter(call -> call.startsWith("soften")).toList();
  }
}
