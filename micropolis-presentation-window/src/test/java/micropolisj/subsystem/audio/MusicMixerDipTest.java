package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The music below a musical signal: at a constant level of a half, which dips to a quarter. */
class MusicMixerDipTest {
  private static final int LONG = 48_000 * 60;
  private static final double FULL = 0.5;
  private static final Duration FADE = Duration.ofMillis(500);
  private static final Duration SECOND = Duration.ofSeconds(1);

  /** Of the short fade at the start of the piece; the dip itself moves more slowly. */
  private static final double LARGEST_STEP = 0.002;

  /** Longer than a dip with both of its fades. */
  private static final Duration WHOLE_DIP = Duration.ofSeconds(3);

  private final MusicMixer mixer = new MusicMixer();
  private final MixerRun run = new MixerRun(mixer);

  @BeforeEach
  void playAPiece() {
    start(LONG, Duration.ZERO);
    run.play(SECOND);
  }

  private void start(int frames, Duration fadeIn) {
    mixer.start(List.of(SignalSource.constant(frames, FULL)), fadeIn, new RecordingMusicListener());
  }

  private void dip() {
    mixer.getLevels().dip(0.5, FADE, SECOND);
  }

  @Test
  void goesDownAndReturnsWithoutAClick() {
    dip();

    assertThat(run.play(WHOLE_DIP).largestStep()).isLessThan(LARGEST_STEP);
  }

  @Test
  void returnsAfterASecondDipDuringTheFirst() {
    dip();
    run.play(SECOND);
    dip();

    assertThat(run.play(WHOLE_DIP).last()).isCloseTo(FULL, within(1e-6));
  }

  @Test
  void doesNotClickAtADipDuringTheReturnOfTheFirst() {
    dip();
    run.play(Duration.ofMillis(1700));
    dip();

    assertThat(run.play(WHOLE_DIP).largestStep()).isLessThan(LARGEST_STEP);
  }

  @Test
  void isBelowTheSignalWhenThePieceChanges() {
    dip();
    run.play(FADE);
    mixer.fadeOut(Duration.ofMillis(100));
    start(LONG, Duration.ofMillis(100));

    assertThat(run.play(FADE).last()).isCloseTo(FULL / 2, within(1e-6));
  }

  @Test
  void returnsAfterAPauseDuringTheDip() {
    dip();
    run.play(FADE);
    mixer.pause(FADE);
    run.play(SECOND);
    mixer.resume(FADE);

    assertThat(run.play(WHOLE_DIP).last()).isCloseTo(FULL, within(1e-6));
  }

  @Test
  void returnsToTheSofterLevelOfAPausedGame() {
    dip();
    mixer.getLevels().soften(0.5, SECOND);

    assertThat(run.play(WHOLE_DIP).last()).isCloseTo(FULL / 2, within(1e-6));
  }

  @Test
  void aPieceAfterASilenceStartsInFullThoughTheOneBeforeEndedInADip() {
    dip();
    run.play(SECOND);
    mixer.fadeOut(Duration.ZERO);
    run.play(FADE);
    start(LONG, Duration.ZERO);

    assertThat(run.play(Duration.ofMillis(100)).last()).isCloseTo(FULL, within(1e-6));
  }
}
