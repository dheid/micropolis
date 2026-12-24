package micropolisj.presentation.client.music;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.foundation.audio.MusicListener;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.Test;

/** The change to the music of the city when a game begins during the start music. */
class MusicGameBeginTest {
  private static final String START = "start";
  private static final String CITY_PIECE = "village-day";
  private static final String PLAY = "play";
  private static final String START_FADE_OUT = "fadeOut PT4S";

  private final MusicStage stage = MusicStage.beforeTheStart(START, CITY_PIECE, "classic-1");

  @Test
  void fadesTheStartMusicOutUnderTheMusicOfTheCity() {
    stage.openStartDialog();

    stage.beginGame(GameMode.MODERN);

    assertThat(stage.getOutput().getCalls()).endsWith(START_FADE_OUT, PLAY);
  }

  @Test
  void playsThePieceThatFitsTheCity() {
    stage.openStartDialog();

    stage.beginGame(GameMode.MODERN);

    assertThat(stage.played()).containsExactly(START, CITY_PIECE);
  }

  @Test
  void fadesTheMusicOfTheCityInOverTheCrossfade() {
    stage.openStartDialog();

    stage.beginGame(GameMode.MODERN);

    assertThat(stage.getOutput().getFadeIns())
        .containsExactly(Duration.ofSeconds(3), MusicOutput.CROSSFADE);
  }

  @Test
  void playsTheClassicPiecesInAClassicCityThatHasMusic() {
    stage.setClassicModeMusic(true);
    stage.openStartDialog();

    stage.beginGame(GameMode.CLASSIC);

    assertThat(stage.played()).containsExactly(START, "classic-1");
  }

  @Test
  void fadesTheStartMusicOutIntoTheSilenceOfAClassicCity() {
    stage.openStartDialog();

    stage.beginGame(GameMode.CLASSIC);

    assertThat(stage.getOutput().getCalls()).endsWith(START_FADE_OUT);
  }

  @Test
  void fadesTheStartMusicOutWhenNoPieceFitsTheCity() {
    MusicStage night = MusicStage.beforeTheStart(START, CITY_PIECE);
    night.setLight(MapLight.NIGHT);
    night.openStartDialog();

    night.beginGame(GameMode.MODERN);

    assertThat(night.getOutput().getCalls()).endsWith(START_FADE_OUT);
  }

  @Test
  void startsOnePieceWhenTheGameBeginsInTheLastSecondsOfTheStartMusic() {
    stage.openStartDialog();
    MusicListener start = stage.getOutput().getListener();
    start.endingSoon();

    stage.beginGame(GameMode.MODERN);
    start.ended();

    assertThat(stage.getOutput().getCalls())
        .endsWith(START_FADE_OUT, PLAY)
        .filteredOn(PLAY::equals)
        .hasSize(2);
  }

  @Test
  void ignoresLateReportsOfTheStartMusic() {
    stage.openStartDialog();
    MusicListener start = stage.getOutput().getListener();
    stage.beginGame(GameMode.MODERN);

    start.endingSoon();
    start.ended();

    assertThat(stage.getScheduler().activeTasks()).isZero();
  }

  @Test
  void leavesTheMusicOfTheCityAloneWhenAnotherCityFollows() {
    stage.openStartDialog();
    stage.beginGame(GameMode.MODERN);

    stage.beginGame(GameMode.MODERN);

    assertThat(stage.getOutput().getCalls())
        .containsOnlyOnce(START_FADE_OUT)
        .filteredOn(PLAY::equals)
        .hasSize(2);
  }

  @Test
  void changesNothingWhileTheDialogStaysOpen() {
    stage.openStartDialog();

    stage.play();

    assertThat(stage.played()).containsExactly(START);
  }
}
