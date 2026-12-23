package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class SoftKneeTest {

  private final MusicMixer mixer = new MusicMixer();
  private final MixerRun run = new MixerRun(mixer);

  private void start(double level) {
    mixer.start(
        List.of(SignalSource.constant(48_000 * 20, level)),
        Duration.ZERO,
        new RecordingMusicListener());
  }

  @Test
  void keepsTheSumOfTwoLoudPiecesWithinFullScale() {
    start(0.89);
    start(0.89);
    run.play(Duration.ofSeconds(1));

    assertThat(run.last()).isBetween(0.95, 1.0);
  }

  @Test
  void leavesASinglePieceAtItsLoudestUnchanged() {
    // a piece is made with a true peak of at most -1 dBTP
    start(0.89);
    run.play(Duration.ofSeconds(1));

    assertThat((float) run.last()).isEqualTo(0.89f);
  }
}
