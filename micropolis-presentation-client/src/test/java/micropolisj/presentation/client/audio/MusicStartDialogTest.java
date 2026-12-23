package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The music while the start dialog is open. */
class MusicStartDialogTest {
  private static final String START = "start";

  private final MusicStage stage = MusicStage.beforeTheStart(START, "village-day");

  @Test
  void waitsUntilTheWindowShows() {
    stage.play();

    assertThat(stage.played()).isEmpty();
  }

  @Test
  void playsTheStartMusic() {
    stage.openStartDialog();

    assertThat(stage.played()).containsExactly(START);
  }

  @Test
  void fadesTheStartMusicInBrieflyEachTimeSoThatItsOpeningIsHeard() {
    stage.openStartDialog();
    stage.finishPiece();
    stage.wake();

    assertThat(stage.getOutput().getFadeIns())
        .containsExactly(Duration.ofSeconds(3), Duration.ofSeconds(3));
  }

  @Test
  void playsNothingWhileTheMusicIsSwitchedOff() {
    stage.switchOff();

    stage.getMusic().begin(/* cityContinued= */ false);

    assertThat(stage.played()).isEmpty();
  }

  @Test
  void startsWhenTheMusicIsSwitchedOnInTheDialog() {
    stage.switchOff();
    stage.getMusic().begin(/* cityContinued= */ false);

    stage.play();

    assertThat(stage.played()).containsExactly(START);
  }

  // the city behind the dialog has the mode that the player chose for new cities
  @Test
  void playsForThoseWhoPreferTheClassicMode() {
    stage.setMode(GameMode.CLASSIC);

    stage.openStartDialog();
    stage.finishPiece();
    stage.wake();

    assertThat(stage.played()).containsExactly(START, START);
  }

  @Test
  void playsAgainAfterALongSilence() {
    stage.openStartDialog();
    stage.finishPiece();

    Duration silence = stage.wake();

    assertThat(silence).isBetween(Duration.ofMinutes(3), Duration.ofMinutes(5));
  }

  @Test
  void schedulesOneWakeUpForTheSilence() {
    stage.openStartDialog();

    stage.finishPiece();

    assertThat(stage.getScheduler().activeTasks()).isOne();
  }

  @Test
  void isSilentWithoutTheStartMusic() {
    MusicStage without = MusicStage.beforeTheStart("village-day");

    without.openStartDialog();

    assertThat(without.played()).isEmpty();
  }

  @Test
  void runsNoTimerWithoutTheStartMusic() {
    MusicStage without = MusicStage.beforeTheStart();

    without.openStartDialog();

    assertThat(without.getScheduler().activeTasks()).isZero();
  }
}
