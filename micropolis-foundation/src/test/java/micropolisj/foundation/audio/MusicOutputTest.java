package micropolisj.foundation.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class MusicOutputTest {

  @Test
  void crossfadesPiecesOverAboutEightSeconds() {
    assertThat(MusicOutput.CROSSFADE).isEqualTo(Duration.ofSeconds(8));
  }

  @Test
  void switchesTheMusicOffOverAboutTwoSeconds() {
    assertThat(MusicOutput.SWITCH_OFF).isEqualTo(Duration.ofSeconds(2));
  }
}
