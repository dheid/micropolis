package micropolisj.subsystem.audio;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundFamily;
import org.junit.jupiter.api.Test;

class MixedSoundOutputLevelTest {
  private final FakeMusicDevice device = FakeMusicDevice.working();
  private final MixedSoundOutput output =
      new MixedSoundOutput(Runnable::run, device, Runnable::run);

  private static URL wave() {
    return checkNotNull(MixedSoundOutputLevelTest.class.getResource("/sounds/bop.wav"));
  }

  @Test
  void opensNoDeviceForASoundAtLevelZero() {
    output.play(new SoundCue(wave(), SoundFamily.BUILDING, 0));

    assertThat(device.getOpened().availablePermits()).isZero();
  }
}
