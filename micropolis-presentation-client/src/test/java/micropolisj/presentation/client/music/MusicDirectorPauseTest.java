package micropolisj.presentation.client.music;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class MusicDirectorPauseTest {
  private static final String START = "start";

  private final MusicStage stage = new MusicStage("village-day");

  @Test
  void playsAtHalfItsLevelWhileThePlayerHasPaused() {
    stage.play();
    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ false);

    stage.getMusic().follow(/* paused= */ true, /* waitingOutOfSight= */ false);

    assertThat(stage.getOutput().getCalls()).endsWith("soften 0.5");
  }

  @Test
  void playsInFullWhenTheGameGoesOn() {
    stage.play();
    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ false);
    stage.getMusic().follow(/* paused= */ true, /* waitingOutOfSight= */ false);

    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ false);

    assertThat(stage.getOutput().getCalls()).endsWith("soften 1.0");
  }

  @Test
  void holdsThePieceWhileTheGameWaitsOutOfSight() {
    stage.play();

    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ true);

    assertThat(stage.getOutput().getCalls()).endsWith("pause PT2S");
  }

  @Test
  void goesOnWithThePieceWhenTheWindowIsBack() {
    stage.play();
    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ true);

    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ false);

    assertThat(stage.getOutput().getCalls()).endsWith("resume PT2S");
  }

  @Test
  void runsNoTimerForASilenceOutOfSight() {
    stage.play();
    stage.finishPiece();

    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ true);

    assertThat(stage.getScheduler().activeTasks()).isZero();
  }

  @Test
  void waitsForTheRestOfTheSilenceWhenTheWindowIsBackSoon() {
    stage.play();
    stage.finishPiece();
    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ true);
    stage.getClock().advance(Duration.ofSeconds(1));

    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ false);

    assertThat(stage.getScheduler().activeTasks()).isOne();
  }

  @Test
  void playsAtOnceWhenTheSilenceEndedOutOfSight() {
    stage.play();
    stage.finishPiece();
    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ true);
    stage.getClock().advance(Duration.ofHours(1));

    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ false);

    assertThat(stage.played()).hasSize(2);
  }

  @Test
  void startsNoStartMusicOutOfSight() {
    MusicStage start = MusicStage.beforeTheStart(START);
    start.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ true);

    start.openStartDialog();

    assertThat(start.played()).isEmpty();
  }

  @Test
  void startsTheStartMusicWhenTheWindowIsBack() {
    MusicStage start = MusicStage.beforeTheStart(START);
    start.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ true);
    start.openStartDialog();

    start.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ false);

    assertThat(start.played()).containsExactly(START);
  }

  @Test
  void runsNoTimerForTheSilenceOfTheStartDialogOutOfSight() {
    MusicStage start = MusicStage.beforeTheStart(START);
    start.openStartDialog();
    start.finishPiece();

    start.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ true);

    assertThat(start.getScheduler().activeTasks()).isZero();
  }
}
