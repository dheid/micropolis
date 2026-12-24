package micropolisj.subsystem.audio;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundFamily;
import org.junit.jupiter.api.Test;

/** The sound output never stops the game, whatever the sound system says. */
class MixedSoundOutputTest {
  private static final String WAVE = "/sounds/bop.wav";

  private final List<Runnable> handedOver = new ArrayList<>();
  private final FakeMusicDevice device = FakeMusicDevice.working();
  private final MixedSoundOutput output =
      new MixedSoundOutput(handedOver::add, device, Runnable::run);

  private static SoundCue cue(String name) {
    URL file = checkNotNull(MixedSoundOutputTest.class.getResource(name), name);
    return new SoundCue(file, SoundFamily.BUILDING, 1);
  }

  private void playAndDecode(String name) {
    output.play(cue(name));
    handedOver.forEach(Runnable::run);
  }

  @Test
  void decodesAWaveFileOffTheCallingThread() {
    output.play(cue(WAVE));

    assertThat(handedOver).hasSize(1);
  }

  @Test
  void playsAWaveFileOnTheDevice() {
    playAndDecode(WAVE);

    assertThat(device.getWritten().availablePermits()).isPositive();
  }

  @Test
  void givesTheDeviceBackWhenTheSoundIsOver() {
    playAndDecode(WAVE);

    assertThat(device.getClosed().availablePermits()).isEqualTo(1);
  }

  @Test
  void decodesAnMp3FileOffTheCallingThread() {
    output.play(cue("/music/effect.mp3"));

    assertThat(handedOver).hasSize(1);
  }

  @Test
  void staysSilentForASoundThatWasStoppedWhileItWasDecoded() {
    output.play(cue("/music/effect.mp3"));
    output.stopAll();
    handedOver.forEach(Runnable::run);

    assertThat(device.getOpened().availablePermits()).isZero();
  }

  @Test
  void stopsWhenNothingPlays() {
    assertThatCode(output::stopAll).doesNotThrowAnyException();
  }

  @Test
  void reportsAFileThatIsNoSoundInsteadOfFailing() {
    assertThatCode(() -> playAndDecode("/micropolism-16.png")).doesNotThrowAnyException();
  }

  @Test
  void playsNothingWithoutADevice() {
    try (FakeMusicDevice missing = FakeMusicDevice.missing()) {
      MixedSoundOutput silent = new MixedSoundOutput(Runnable::run, missing, Runnable::run);

      assertThatCode(() -> silent.play(cue(WAVE))).doesNotThrowAnyException();
    }
  }
}
