package micropolisj.foundation.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import org.junit.jupiter.api.Test;

class SoundCueTest {

  @Test
  void carriesTheFamilyThatItWasGiven() throws IOException {
    SoundCue cue = new SoundCue(URI.create("file:/bop.wav").toURL(), SoundFamily.NEWS);

    assertThat(cue.family()).isEqualTo(SoundFamily.NEWS);
  }
}
