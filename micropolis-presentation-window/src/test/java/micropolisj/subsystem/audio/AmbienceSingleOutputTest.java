package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.audio.AmbienceOutput;
import micropolisj.foundation.audio.AmbientLoop;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.subsystem.audio.sample.Tones;
import org.junit.jupiter.api.Test;

/** When the single sounds of the ambience are decoded, and what happens without a device. */
class AmbienceSingleOutputTest {
  private static final Duration FADE = Duration.ofMillis(20);
  private static final URL LOOP = Tones.url("effect.mp3");

  private final List<Runnable> decoding = new ArrayList<>();
  private final List<Runnable> playing = new ArrayList<>();
  private final FakeMusicDevice device = FakeMusicDevice.working();
  private final AmbienceOutput output =
      new MixedSoundOutput(decoding::add, device, playing::add).getAmbience();

  private void decode() {
    List.copyOf(decoding).forEach(Runnable::run);
    decoding.clear();
  }

  @Test
  void playsASingleSoundToItsEnd() {
    output.playOnce(LOOP, 1, SoundPlacement.CENTRED);
    decode();
    playing.forEach(Runnable::run);

    // three seconds in blocks of 10 ms, and what fills the last frame of the file
    assertThat(device.getWritten().availablePermits()).isBetween(300, 305);
  }

  @Test
  void leavesOutASingleSoundThatIsFadedOutWhileItIsDecoded() {
    output.playOnce(LOOP, 1, SoundPlacement.CENTRED);
    output.fadeOut(FADE);
    decode();

    assertThat(playing).isEmpty();
  }

  @Test
  void decodesNothingAnewWithoutADevice() {
    try (FakeMusicDevice missing = FakeMusicDevice.missing()) {
      AmbienceOutput silent =
          new MixedSoundOutput(decoding::add, missing, Runnable::run).getAmbience();
      silent.playLoops(List.of(new AmbientLoop(LOOP, 1)), FADE);
      decode();
      silent.playLoops(List.of(new AmbientLoop(LOOP, 1)), FADE);

      assertThat(decoding).isEmpty();
    }
  }
}
