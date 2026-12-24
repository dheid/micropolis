package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.Duration;
import java.util.List;
import micropolisj.subsystem.audio.sample.PcmSource;
import org.junit.jupiter.api.Test;

class MusicMixerLayersTest {

  private static final int LONG = 48_000 * 20;
  private static final Duration SECOND = Duration.ofSeconds(1);

  private final MusicMixer mixer = new MusicMixer();
  private final MixerRun run = new MixerRun(mixer);

  private void start(PcmSource... layers) {
    mixer.start(List.of(layers), Duration.ZERO, new RecordingMusicListener());
  }

  private static SignalSource rising(double sign) {
    return new SignalSource(LONG, frame -> sign * frame / LONG, frame -> sign * frame / LONG);
  }

  @Test
  void layersStayInStepOverTheWholePiece() {
    start(rising(1), rising(-1));

    assertThat(run.play(Duration.ofSeconds(21)).channel(0)).containsOnly(0f);
  }

  @Test
  void setsTheLevelOfEachLayer() {
    start(SignalSource.constant(LONG, 0.25), SignalSource.constant(LONG, 0.5));
    mixer.setLayerLevels(List.of(1.0, 0.5), SECOND);
    run.play(Duration.ofSeconds(2));

    assertThat(run.last()).isCloseTo(0.5, within(1e-6));
  }

  @Test
  void changesTheLevelOfALayerWithoutAStep() {
    start(SignalSource.constant(LONG, 0.25), SignalSource.constant(LONG, 0.5));
    run.play(SECOND);
    mixer.setLayerLevels(List.of(0.0, 0.0), Duration.ZERO);

    // the fade-in at the start steps by 0.0025; a jump of the levels would step by 0.75
    assertThat(run.play(SECOND).largestStep()).isLessThan(0.003);
  }

  @Test
  void aPieceOfOneFilePlaysInFullWhateverTheLayerLevels() {
    start(SignalSource.constant(LONG, 0.25));
    mixer.setLayerLevels(List.of(0.0), Duration.ZERO);
    run.play(SECOND);

    assertThat(run.last()).isEqualTo(0.25);
  }

  @Test
  void theLongerLayerPlaysOnAfterTheShorterOne() {
    start(SignalSource.constant(48_000, 0.25), SignalSource.constant(LONG, 0.5));
    run.play(Duration.ofSeconds(2));

    assertThat(run.last()).isEqualTo(0.5);
  }
}
