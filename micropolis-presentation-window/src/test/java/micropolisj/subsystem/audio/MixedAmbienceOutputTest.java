package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.audio.AmbienceOutput;
import micropolisj.foundation.audio.AmbientLoop;
import micropolisj.subsystem.audio.sample.Tones;
import org.junit.jupiter.api.Test;

/** When the ambience decodes a file and when it uses the device; nothing here runs in parallel. */
class MixedAmbienceOutputTest {
  private static final Duration FADE = Duration.ofMillis(20);
  private static final URL LOOP = Tones.url("effect.mp3");

  private final List<Runnable> decoding = new ArrayList<>();
  private final List<Runnable> playing = new ArrayList<>();
  private final FakeMusicDevice device = FakeMusicDevice.working();
  private final AmbienceOutput output =
      new MixedSoundOutput(decoding::add, device, playing::add).getAmbience();

  private void play(URL file) {
    output.playLoops(List.of(new AmbientLoop(file, 1)), FADE);
  }

  private void decode() {
    List.copyOf(decoding).forEach(Runnable::run);
    decoding.clear();
  }

  @Test
  void decodesALoopOffTheCallingThread() {
    play(LOOP);

    assertThat(decoding).hasSize(1);
  }

  @Test
  void decodesALoopOnlyOnceWhileItIsWanted() {
    play(LOOP);
    play(LOOP);
    decode();
    play(LOOP);

    assertThat(decoding).isEmpty();
  }

  @Test
  void playsALoopOnceItIsDecoded() {
    play(LOOP);
    decode();

    assertThat(playing).hasSize(1);
  }

  @Test
  void leavesOutALoopThatIsNoLongerWantedOnceItIsDecoded() {
    play(LOOP);
    output.playLoops(List.of(), FADE);
    decode();

    assertThat(playing).isEmpty();
  }

  @Test
  void triesAFileThatCannotBeDecodedOnlyOnce() {
    play(Tones.url("generate-tones.sh"));
    decode();
    play(Tones.url("generate-tones.sh"));

    assertThat(decoding).isEmpty();
  }

  @Test
  void givesTheDeviceBackOnceEverythingIsFadedOut() {
    play(LOOP);
    decode();
    output.fadeOut(FADE);
    playing.forEach(Runnable::run);

    assertThat(device.getClosed().availablePermits()).isOne();
  }
}
