package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The music when a game begins while no start music plays. */
class MusicGameBeginSilenceTest {
  private static final String START = "start";
  private static final String CITY_PIECE = "village-day";

  private final MusicStage stage = MusicStage.beforeTheStart(START, CITY_PIECE);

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

  @Test
  void fadesTheFirstPieceInSlowlyWithoutTheStartMusic() {
    MusicStage without = MusicStage.beforeTheStart(CITY_PIECE);
    without.openStartDialog();

    without.beginGame(GameMode.MODERN);

    assertThat(without.getOutput().getFadeIns()).containsExactly(MusicDirector.FIRST_FADE_IN);
  }
}
