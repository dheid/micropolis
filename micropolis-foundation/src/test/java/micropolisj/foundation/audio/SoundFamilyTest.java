package micropolisj.foundation.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class SoundFamilyTest {

  @Test
  void orderTheFamiliesFromTheMostImportantOne() {
    assertThat(SoundFamily.values())
        .containsExactly(
            SoundFamily.SIGNAL,
            SoundFamily.DISASTER,
            SoundFamily.WARNING,
            SoundFamily.NEWS,
            SoundFamily.BUILDING,
            SoundFamily.INTERFACE,
            SoundFamily.AMBIENCE);
  }

  @Test
  void neverDropsSignalsDisastersAndWarnings() {
    assertThat(Arrays.stream(SoundFamily.values()).filter(SoundFamily::neverDropped))
        .containsExactly(SoundFamily.SIGNAL, SoundFamily.DISASTER, SoundFamily.WARNING);
  }
}
