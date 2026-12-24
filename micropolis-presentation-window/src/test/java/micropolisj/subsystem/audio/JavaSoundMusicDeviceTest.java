package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.subsystem.audio.sample.StereoAudio;
import org.junit.jupiter.api.Test;

/** How much the line of the device holds back, which needs no device to tell. */
class JavaSoundMusicDeviceTest {

  @Test
  void answersTheHandSoonerForEffectsThanForMusic() {
    assertThat(JavaSoundMusicDevice.forEffects().getBufferFrames())
        .isEqualTo(StereoAudio.frames(Duration.ofMillis(40)));
  }

  @Test
  void keepsTheLongerBufferForTheMusic() {
    assertThat(JavaSoundMusicDevice.forMusic().getBufferFrames())
        .isEqualTo(StereoAudio.frames(Duration.ofMillis(100)));
  }
}
