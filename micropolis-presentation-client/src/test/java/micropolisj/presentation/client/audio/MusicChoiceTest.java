package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.MusicStyle;
import org.junit.jupiter.api.Test;

/** A change of what plays, by the settings or by the mode of the city, while it plays. */
class MusicChoiceTest {
  private static final String CLASSIC_PIECE = "classic-1";
  private static final String MODERN_PIECE = "village-day";
  private static final String FADE_OUT = "fadeOut PT2S";

  private final MusicStage stage = new MusicStage(CLASSIC_PIECE, "classic-2", MODERN_PIECE);

  @Test
  void playsAtOnceWhenTheMusicOfTheClassicModeIsSwitchedOn() {
    stage.setMode(GameMode.CLASSIC);
    stage.play();
    stage.setClassicModeMusic(true);

    stage.play();

    assertThat(stage.played()).containsExactly(CLASSIC_PIECE);
  }

  @Test
  void fadesOutWhenTheMusicOfTheClassicModeIsSwitchedOff() {
    stage.setMode(GameMode.CLASSIC);
    stage.setClassicModeMusic(true);
    stage.play();
    stage.setClassicModeMusic(false);

    stage.play();

    assertThat(stage.getOutput().getCalls()).endsWith(FADE_OUT);
  }

  @Test
  void startsNothingAfterTheMusicOfTheClassicModeIsSwitchedOff() {
    stage.setMode(GameMode.CLASSIC);
    stage.setClassicModeMusic(true);
    stage.play();
    stage.finishPiece();
    stage.finishPiece();
    stage.setClassicModeMusic(false);

    stage.play();

    assertThat(stage.getScheduler().activeTasks()).isZero();
  }

  @Test
  void leavesAModernCityAloneWhenTheMusicOfTheClassicModeIsSwitched() {
    stage.play();
    stage.setClassicModeMusic(true);

    stage.play();

    assertThat(stage.getOutput().getCalls()).containsOnlyOnce("play").doesNotContain(FADE_OUT);
  }

  @Test
  void fadesOutAndThenPlaysTheOtherStyle() {
    stage.play();
    stage.setStyle(MusicStyle.CLASSIC);

    stage.play();

    assertThat(stage.getOutput().getCalls()).endsWith(FADE_OUT, "play");
  }

  @Test
  void beginsTheOtherStyleGently() {
    stage.play();
    stage.setStyle(MusicStyle.CLASSIC);

    stage.play();

    assertThat(stage.getOutput().getFadeIns())
        .containsExactly(Duration.ofSeconds(20), MusicOutput.CROSSFADE);
  }

  @Test
  void endsASilenceWithTheOtherStyle() {
    stage.play();
    stage.finishPiece();
    stage.setStyle(MusicStyle.CLASSIC);

    stage.play();

    assertThat(stage.played()).containsExactly(MODERN_PIECE, CLASSIC_PIECE);
  }

  @Test
  void runsNoTimerForTheClassicStyleWithoutItsPieces() {
    MusicStage without = new MusicStage(MODERN_PIECE);
    without.play();
    without.setStyle(MusicStyle.CLASSIC);

    without.play();

    assertThat(without.getScheduler().activeTasks()).isZero();
  }

  @Test
  void fadesOutAndThenPlaysTheMusicOfTheOtherMode() {
    stage.setClassicModeMusic(true);
    stage.play();
    stage.setMode(GameMode.CLASSIC);

    stage.play();

    assertThat(stage.getOutput().getCalls()).endsWith(FADE_OUT, "play");
  }

  @Test
  void playsTheMusicOfTheOtherMode() {
    stage.setClassicModeMusic(true);
    stage.play();
    stage.setMode(GameMode.CLASSIC);

    stage.play();

    assertThat(stage.played()).containsExactly(MODERN_PIECE, CLASSIC_PIECE);
  }
}
