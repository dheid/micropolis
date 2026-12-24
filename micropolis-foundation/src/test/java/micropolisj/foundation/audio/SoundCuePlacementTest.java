package micropolisj.foundation.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.URL;
import org.junit.jupiter.api.Test;

class SoundCuePlacementTest {
  @Test
  void isCentredWhenNoPlaceIsNamed() throws Exception {
    URL file = URI.create("file:/bop.wav").toURL();

    assertThat(new SoundCue(file, SoundFamily.INTERFACE, 1).placement())
        .isEqualTo(SoundPlacement.CENTRED);
  }
}
