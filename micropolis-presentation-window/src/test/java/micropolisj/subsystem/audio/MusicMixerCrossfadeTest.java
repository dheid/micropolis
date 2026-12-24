package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.Duration;
import java.util.List;
import micropolisj.subsystem.audio.sample.PcmSource;
import org.junit.jupiter.api.Test;

/** How one piece follows another. */
class MusicMixerCrossfadeTest {

  private static final int LONG = 48_000 * 60;
  private static final Duration SECOND = Duration.ofSeconds(1);

  private final MusicMixer mixer = new MusicMixer();
  private final MixerRun run = new MixerRun(mixer);

  private void start(PcmSource source, Duration fadeIn) {
    mixer.start(List.of(source), fadeIn, new RecordingMusicListener());
  }

  /** A piece on the left fades into one on the right, a second into the playing of the first. */
  private void startRightOverLeft() {
    start(new SignalSource(LONG, frame -> 0.5, frame -> 0), Duration.ZERO);
    run.play(SECOND);
    start(new SignalSource(LONG, frame -> 0, frame -> 0.5), SECOND);
  }

  @Test
  void leavesThePlayingPieceAloneSoThatItsEndRingsOut() {
    startRightOverLeft();
    run.play(SECOND);

    assertThat(run.channel(0)[72_000]).isEqualTo(0.5f);
  }

  @Test
  void fadesTheNextPieceInWithEqualPower() {
    startRightOverLeft();
    run.play(SECOND);

    // half way, a quarter of a sine has reached the square root of a half
    assertThat((double) run.channel(1)[72_000]).isCloseTo(0.5 * Math.sqrt(0.5), within(1e-3));
  }

  @Test
  void crossfadesWithEqualPowerWhenTheCallerFadesThePlayingPieceOut() {
    start(new SignalSource(LONG, frame -> 0.5, frame -> 0), Duration.ZERO);
    run.play(SECOND);
    mixer.fadeOut(SECOND);
    start(new SignalSource(LONG, frame -> 0, frame -> 0.5), SECOND);
    run.play(SECOND);

    assertThat(Math.hypot(run.channel(0)[72_000], run.channel(1)[72_000]))
        .isCloseTo(0.5, within(1e-3));
  }

  @Test
  void aThirdPieceEndsTheOldestOneQuickly() {
    start(new SignalSource(LONG, frame -> 0.5, frame -> 0), Duration.ZERO);
    run.play(SECOND);
    start(new SignalSource(LONG, frame -> 0, frame -> 0.5), Duration.ofSeconds(8));
    run.play(SECOND);
    start(new SignalSource(LONG, frame -> 0, frame -> 0.5), Duration.ofSeconds(8));
    run.play(Duration.ofMillis(200));

    assertThat(run.last()).isZero();
  }
}
