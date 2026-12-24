package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import micropolisj.subsystem.audio.sample.PcmSource;
import org.junit.jupiter.api.Test;

class MusicMixerFadeTest {

  private static final int LONG = 48_000 * 60;
  private static final Duration SECOND = Duration.ofSeconds(1);

  private final MusicMixer mixer = new MusicMixer();
  private final MixerRun run = new MixerRun(mixer);
  private final RecordingMusicListener listener = new RecordingMusicListener();

  private void start(PcmSource source, Duration fadeIn) {
    mixer.start(List.of(source), fadeIn, listener);
  }

  @Test
  void fadesInFromSilenceWithoutAStep() {
    run.play(Duration.ofMillis(10));
    start(SignalSource.constant(LONG, 0.5), Duration.ZERO);

    assertThat(run.play(SECOND).largestStep()).isLessThan(0.002);
  }

  @Test
  void aFadeThatInterruptsAnotherStartsAtTheLevelReached() {
    start(SignalSource.constant(LONG, 0.5), SECOND);
    run.play(Duration.ofMillis(500));
    mixer.fadeOut(Duration.ofMillis(100));

    assertThat(run.play(SECOND).largestStep()).isLessThan(0.001);
  }

  @Test
  void aLongerFadeOutDoesNotHoldBackARunningOne() {
    start(SignalSource.constant(LONG, 0.5), Duration.ZERO);
    run.play(SECOND);
    mixer.fadeOut(SECOND);
    mixer.fadeOut(Duration.ofSeconds(8));
    run.play(SECOND);

    assertThat(mixer.isEmpty()).isTrue();
  }

  @Test
  void stopDiscardsThePieceAfterTheFadeAgainstAClick() {
    start(SignalSource.constant(LONG, 0.5), Duration.ZERO);
    run.play(SECOND);
    mixer.fadeOut(Duration.ZERO);
    run.play(Duration.ofMillis(10));

    assertThat(mixer.isEmpty()).isTrue();
  }

  @Test
  void closesTheFileOfAPieceThatWasFadedOut() {
    try (SignalSource source = SignalSource.constant(LONG, 0.5)) {
      start(source, Duration.ZERO);
      mixer.fadeOut(SECOND);
      run.play(SECOND);

      assertThat(source.isClosed()).isTrue();
    }
  }

  @Test
  void aPieceThatWasFadedOutCallsNothing() {
    start(SignalSource.constant(48_000, 0.5), Duration.ZERO);
    mixer.fadeOut(Duration.ofSeconds(8));
    run.play(Duration.ofSeconds(2));

    assertThat(listener.getCalls()).isEmpty();
  }
}
