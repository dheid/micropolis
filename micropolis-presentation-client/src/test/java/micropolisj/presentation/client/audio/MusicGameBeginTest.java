package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The music when a game begins, which replaces the city behind the start dialog. */
class MusicGameBeginTest {
  private static final String START = "start";
  private static final String CITY_PIECE = "village-day";

  private final MusicStage stage = MusicStage.beforeTheStart(START, CITY_PIECE);

  @Test
  void leavesTheStartMusicAlone() {
    stage.openStartDialog();

    stage.beginGame(GameMode.MODERN);

    assertThat(stage.getOutput().getCalls())
        .containsOnlyOnce("play")
        .noneMatch(call -> call.startsWith("fadeOut"));
  }

  @Test
  void crossfadesToTheMusicOfTheCityAtTheEndOfTheStartMusic() {
    stage.openStartDialog();
    stage.beginGame(GameMode.MODERN);

    stage.getOutput().getListener().endingSoon();

    assertThat(stage.played()).containsExactly(START, CITY_PIECE);
  }

  @Test
  void leavesTheStartMusicAloneWhenTheRunningCityBecomesClassic() {
    stage.openStartDialog();
    stage.beginGame(GameMode.MODERN);
    stage.setMode(GameMode.CLASSIC);

    stage.play();

    assertThat(stage.getOutput().getCalls()).noneMatch(call -> call.startsWith("fadeOut"));
  }

  @Test
  void followsTheStartMusicWithSilenceInAClassicCity() {
    stage.openStartDialog();
    stage.beginGame(GameMode.CLASSIC);

    stage.finishPiece();

    assertThat(stage.played()).containsExactly(START);
  }

  @Test
  void runsNoTimerInAClassicCityAfterTheStartMusic() {
    stage.openStartDialog();
    stage.finishPiece();

    stage.beginGame(GameMode.CLASSIC);

    assertThat(stage.getScheduler().activeTasks()).isZero();
  }

  @Test
  void endsTheSilenceOfTheDialogWithTheMusicOfTheCity() {
    stage.openStartDialog();
    stage.finishPiece();

    stage.beginGame(GameMode.MODERN);

    assertThat(stage.played()).containsExactly(START, CITY_PIECE);
  }

  @Test
  void fadesTheMusicOfTheCityInAfterTheSilenceOfTheDialog() {
    stage.openStartDialog();
    stage.finishPiece();

    stage.beginGame(GameMode.MODERN);

    assertThat(stage.getOutput().getFadeIns())
        .containsExactly(Duration.ofSeconds(3), MusicOutput.CROSSFADE);
  }

  @Test
  void playsTheMusicOfTheCityWhenTheGameBeginsInTheLastSecondsOfTheStartMusic() {
    stage.openStartDialog();
    stage.getOutput().getListener().endingSoon();

    stage.beginGame(GameMode.MODERN);

    assertThat(stage.played()).containsExactly(START, CITY_PIECE);
  }

  @Test
  void playsTheMusicOfTheCityAtOnceWithoutTheStartMusic() {
    MusicStage without = MusicStage.beforeTheStart(CITY_PIECE);
    without.openStartDialog();

    without.beginGame(GameMode.MODERN);

    assertThat(without.played()).containsExactly(CITY_PIECE);
  }

  @Test
  void playsTheMusicOfTheCityThatIsContinuedWithoutTheDialog() {
    stage.beginGame(GameMode.MODERN);

    stage.getMusic().begin(/* cityContinued= */ true);

    assertThat(stage.played()).containsExactly(CITY_PIECE);
  }
}
