package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The music when a city with other music is founded or loaded while the player has a choice. */
class MusicOtherCityTest {
  private static final String CLASSIC_PIECE = "classic-1";
  private static final String MODERN_PIECE = "village-day";
  private static final String PLAY = "play";
  private static final String FADE_OUT = "fadeOut PT2S";

  private final MusicStage stage =
      MusicStage.beforeTheStart(CLASSIC_PIECE, "classic-2", MODERN_PIECE);

  private void continueACity(GameMode mode) {
    stage.setClassicModeMusic(true);
    stage.beginGame(mode);
    stage.getMusic().begin(/* cityContinued= */ true);
  }

  @Test
  void letsThePieceOfTheOtherModePlayToItsEnd() {
    continueACity(GameMode.CLASSIC);

    stage.beginGame(GameMode.MODERN);

    assertThat(stage.getOutput().getCalls()).containsOnlyOnce(PLAY).doesNotContain(FADE_OUT);
  }

  @Test
  void followsWithTheMusicOfTheNewCity() {
    continueACity(GameMode.MODERN);
    stage.beginGame(GameMode.CLASSIC);

    stage.finishPiece();
    stage.wake();

    assertThat(stage.played()).containsExactly(MODERN_PIECE, CLASSIC_PIECE);
  }

  @Test
  void fadesThePieceOfTheCityBeforeOutWhenAChoiceChangesTheMusic() {
    continueACity(GameMode.MODERN);
    stage.setClassicModeMusic(false);
    stage.beginGame(GameMode.CLASSIC);
    stage.setClassicModeMusic(true);

    stage.play();

    assertThat(stage.getOutput().getCalls()).endsWith(FADE_OUT, PLAY);
  }

  @Test
  void leavesThePieceThatFitsAgainAlone() {
    continueACity(GameMode.MODERN);
    stage.beginGame(GameMode.CLASSIC);
    stage.setMode(GameMode.MODERN);

    stage.play();

    assertThat(stage.getOutput().getCalls()).containsOnlyOnce(PLAY).doesNotContain(FADE_OUT);
  }

  @Test
  void runsNoTimerAfterThePieceWithoutThePiecesOfTheClassicMode() {
    MusicStage without = new MusicStage(MODERN_PIECE);
    without.setClassicModeMusic(true);
    without.play();
    without.beginGame(GameMode.CLASSIC);

    without.finishPiece();

    assertThat(without.getScheduler().activeTasks()).isZero();
  }

  @Test
  void endsTheTimerOfASilenceWithoutThePiecesOfTheClassicMode() {
    MusicStage without = new MusicStage(MODERN_PIECE);
    without.setClassicModeMusic(true);
    without.play();
    without.finishPiece();

    without.beginGame(GameMode.CLASSIC);

    assertThat(without.getScheduler().activeTasks()).isZero();
  }
}
