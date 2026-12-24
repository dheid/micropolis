package micropolisj.presentation.client.music;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.foundation.audio.MusicListener;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** What is heard when a disaster strikes. */
class DisasterMusicBeginTest {
  private static final String FADE_OUT = "fadeOut PT4S";
  private static final String PLAY = "play";

  private final DisasterStage stage = DisasterStage.playing();

  @ParameterizedTest
  @CsvSource({
    "FIRE, disaster-fire",
    "MELTDOWN, disaster-fire",
    "FLOOD, disaster-nature",
    "TORNADO, disaster-nature",
    "EARTHQUAKE, disaster-nature",
    "MONSTER, disaster-monster"
  })
  void playsThePieceOfTheDisaster(Disaster disaster, String piece) {
    stage.strike(disaster);

    assertThat(stage.getCity().played()).hasSize(2).endsWith(piece);
  }

  @Test
  void leavesTheMusicAloneWhenAnAirplaneCrashes() {
    stage.getCity().getMusic().received(MicropolisMessage.PLANECRASH_REPORT);

    assertThat(stage.getCity().played()).hasSize(1);
  }

  @Test
  void fadesThePieceThatPlaysOutUnderTheDisaster() {
    stage.strike(Disaster.FIRE);

    assertThat(stage.calls()).endsWith(PLAY, FADE_OUT, PLAY);
  }

  @Test
  void beginsSoftly() {
    stage.strike(Disaster.FIRE);

    assertThat(stage.getCity().getOutput().getFadeIns()).endsWith(Duration.ofSeconds(4));
  }

  @Test
  void beginsOutOfTheSilenceBetweenTwoPieces() {
    stage.getCity().finishPiece();

    stage.strike(Disaster.FLOOD);

    assertThat(stage.getCity().played()).endsWith(DisasterStage.NATURE);
  }

  @Test
  void startsNoPieceOfTheCityWhenThatSilenceWouldHaveEnded() {
    stage.getCity().finishPiece();
    stage.strike(Disaster.FLOOD);

    stage.getCity().wake();

    assertThat(stage.getCity().played()).hasSize(2).endsWith(DisasterStage.NATURE);
  }

  @Test
  void ignoresLateReportsOfThePieceThatFadedOut() {
    MusicListener faded = stage.getCity().getOutput().getListener();
    stage.strike(Disaster.FIRE);

    faded.endingSoon();
    faded.ended();

    assertThat(stage.timers()).isOne();
  }

  @Test
  void takesThePlaceOfTheStartMusic() {
    DisasterStage start =
        new DisasterStage(MusicStage.beforeTheStart("start", DisasterStage.MONSTER));
    start.getCity().openStartDialog();

    start.strike(Disaster.MONSTER);

    assertThat(start.calls()).endsWith(PLAY, FADE_OUT, PLAY);
  }

  @Test
  void takesThePlaceOfTheFirstPieceOfAGameThatJustBegan() {
    DisasterStage start =
        new DisasterStage(
            MusicStage.beforeTheStart("start", DisasterStage.DAY, DisasterStage.MONSTER));
    start.getCity().openStartDialog();
    start.getCity().beginGame(GameMode.MODERN);

    start.strike(Disaster.MONSTER);

    assertThat(start.getCity().played())
        .containsExactly("start", DisasterStage.DAY, DisasterStage.MONSTER);
  }
}
