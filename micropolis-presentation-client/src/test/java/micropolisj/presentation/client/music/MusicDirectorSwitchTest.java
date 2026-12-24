package micropolisj.presentation.client.music;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.audio.MusicListener;
import org.junit.jupiter.api.Test;

class MusicDirectorSwitchTest {
  private final MusicStage stage = new MusicStage("village-day", "village-day-2");

  @Test
  void startsNothingOnALateReportAfterSwitchingOff() {
    stage.play();
    MusicListener report = stage.getOutput().getListener();
    stage.switchOff();

    report.endingSoon();
    report.ended();

    assertThat(stage.played()).hasSize(1);
  }

  @Test
  void runsNoTimerAfterSwitchingOff() {
    stage.play();
    stage.finishPiece();
    stage.finishPiece();

    stage.switchOff();

    assertThat(stage.getScheduler().activeTasks()).isZero();
  }

  // a piece that cannot be played reports nothing, so switching off and on has to repair that
  @Test
  void startsAPieceAtOnceWhenTheMusicIsSwitchedOnAgain() {
    stage.play();
    stage.switchOff();

    stage.play();

    assertThat(stage.played()).hasSize(2).doesNotHaveDuplicates();
  }
}
