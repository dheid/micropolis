package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.Duration;
import java.util.List;
import micropolisj.subsystem.audio.sample.PcmSource;
import org.junit.jupiter.api.Test;

class MusicMixerPauseTest {

  private static final int LONG = 48_000 * 20;
  private static final Duration SECOND = Duration.ofSeconds(1);
  private static final Duration TENTH = Duration.ofMillis(100);

  private final MusicMixer mixer = new MusicMixer();
  private final MixerRun run = new MixerRun(mixer);

  private void start(PcmSource source) {
    mixer.start(List.of(source), Duration.ZERO, new RecordingMusicListener());
  }

  @Test
  void isHeldOnceTheFadeOfThePauseIsOver() {
    start(SignalSource.constant(LONG, 0.5));
    mixer.pause(TENTH);
    run.play(TENTH);

    assertThat(mixer.isHeld()).isTrue();
  }

  @Test
  void fadesIntoThePauseWithoutAStep() {
    start(SignalSource.constant(LONG, 0.5));
    run.play(SECOND);
    mixer.pause(TENTH);
    run.play(SECOND);
    mixer.resume(TENTH);

    assertThat(run.play(SECOND).largestStep()).isLessThan(0.002);
  }

  @Test
  void goesOnAtTheSamePlace() {
    start(new SignalSource(LONG, frame -> (double) frame / LONG, frame -> 0));
    run.play(SECOND);
    mixer.pause(TENTH);
    run.play(SECOND);
    mixer.resume(TENTH);
    run.play(SECOND);

    // two seconds and the fade of the pause were played, the second in the pause was not
    assertThat(run.last()).isCloseTo((48_000 * 2 + 4800 - 1.0) / LONG, within(1e-6));
  }

  @Test
  void aFadeOutWhileHeldDiscardsThePiece() {
    start(SignalSource.constant(LONG, 0.5));
    mixer.pause(TENTH);
    run.play(SECOND);
    mixer.fadeOut(Duration.ofSeconds(2));

    assertThat(mixer.isEmpty()).isTrue();
  }

  @Test
  void aPieceStartedInThePauseWaits() {
    mixer.pause(Duration.ZERO);
    run.play(TENTH);
    start(SignalSource.constant(LONG, 0.5));

    assertThat(run.play(SECOND).channel(0)).containsOnly(0f);
  }
}
