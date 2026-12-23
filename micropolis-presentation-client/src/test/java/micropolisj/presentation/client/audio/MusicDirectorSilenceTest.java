package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.Test;

class MusicDirectorSilenceTest {
  private static final String DAY_PIECE = "village-day";
  private final MusicStage stage = new MusicStage(DAY_PIECE);

  @Test
  void runsNoTimerWhileAPiecePlays() {
    stage.play();

    assertThat(stage.getScheduler().activeTasks()).isZero();
  }

  @Test
  void schedulesOneWakeUpForASilence() {
    stage.play();

    stage.finishPiece();

    assertThat(stage.getScheduler().activeTasks()).isOne();
  }

  @Test
  void repeatsAPieceAfterALongSilence() {
    stage.play();
    stage.finishPiece();

    Duration silence = stage.wake();

    assertThat(silence).isBetween(Duration.ofMinutes(3), Duration.ofMinutes(5));
  }

  @Test
  void pausesBrieflyBetweenTwoPieces() {
    MusicStage two = new MusicStage(DAY_PIECE, "village-day-2");
    two.play();
    two.finishPiece();

    assertThat(two.wake()).isEqualTo(Duration.ofSeconds(8));
  }

  @Test
  void letsAPieceRingOutBeforeTheNextOne() {
    MusicStage two = new MusicStage(DAY_PIECE, "village-day-2");
    two.play();
    two.getOutput().getListener().endingSoon();

    assertThat(two.played()).hasSize(1);
  }

  @Test
  void looksForAPieceAgainAfterASilenceWithoutOne() {
    stage.setLight(MapLight.NIGHT);
    stage.play();
    stage.setLight(MapLight.DAY);

    stage.wake();

    assertThat(stage.played()).containsExactly(DAY_PIECE);
  }

  @Test
  void choosesAnewWhenTheTimeOfDayChangedDuringTheSilence() {
    MusicStage two = new MusicStage(DAY_PIECE, "village-night");
    two.play();
    two.finishPiece();
    two.setLight(MapLight.NIGHT);

    two.wake();

    assertThat(two.played()).containsExactly(DAY_PIECE, "village-night");
  }

  @Test
  void runsNoTimerInTheClassicMode() {
    stage.play();
    stage.finishPiece();
    stage.setMode(GameMode.CLASSIC);

    stage.play();

    assertThat(stage.getScheduler().activeTasks()).isZero();
  }

  @Test
  void cancelsTheWakeUpWhenTheGameEnds() {
    stage.play();
    stage.finishPiece();

    stage.getMusic().close();

    assertThat(stage.getScheduler().activeTasks()).isZero();
  }
}
