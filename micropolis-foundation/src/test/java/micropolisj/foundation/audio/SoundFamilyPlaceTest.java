package micropolisj.foundation.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class SoundFamilyPlaceTest {
  @Test
  void hasAPlaceForWhatHappensOnTheMap() {
    assertThat(Arrays.stream(SoundFamily.values()).filter(SoundFamily::placed))
        .containsExactly(
            SoundFamily.DISASTER, SoundFamily.WARNING, SoundFamily.BUILDING, SoundFamily.AMBIENCE);
  }
}
