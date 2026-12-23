package micropolisj.subsystem.audio;

import static micropolisj.subsystem.audio.RecordingMusicListener.ENDING_SOON_CALL;
import static micropolisj.subsystem.audio.RecordingMusicListener.END_CALL;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import micropolisj.foundation.audio.MusicOutput;
import org.junit.jupiter.api.Test;

class MusicMixerEndTest {

  private static final int TWENTY_SECONDS = 48_000 * 20;

  private final MusicMixer mixer = new MusicMixer();
  private final MixerRun run = new MixerRun(mixer);
  private final RecordingMusicListener listener = new RecordingMusicListener();

  private void start(int frames) {
    mixer.start(List.of(SignalSource.constant(frames, 0.5)), Duration.ZERO, listener);
  }

  @Test
  void staysQuietBeforeTheCrossfadeBeforeTheEnd() {
    start(TWENTY_SECONDS);
    run.play(Duration.ofMillis(11_990));

    assertThat(listener.getCalls()).isEmpty();
  }

  @Test
  void reportsTheComingEndACrossfadeBeforeIt() {
    start(TWENTY_SECONDS);
    run.play(Duration.ofSeconds(20).minus(MusicOutput.CROSSFADE).plusMillis(20));

    assertThat(listener.getCalls()).containsExactly(ENDING_SOON_CALL);
  }

  @Test
  void reportsTheEndOnceAfterTheComingEnd() {
    start(TWENTY_SECONDS);
    run.play(Duration.ofSeconds(22));

    assertThat(listener.getCalls()).containsExactly(ENDING_SOON_CALL, END_CALL);
  }

  @Test
  void playsAPieceToItsLastFrame() {
    start(2000);
    run.play(Duration.ofSeconds(1));

    // its last 10 ms are faded, against a file that breaks off
    assertThat(run.channel(0)[1500]).isEqualTo(0.5f);
  }

  @Test
  void aPieceThatBreaksOffEndsWithoutAStep() {
    start(48_000);

    assertThat(run.play(Duration.ofSeconds(2)).largestStep()).isLessThan(0.002);
  }
}
