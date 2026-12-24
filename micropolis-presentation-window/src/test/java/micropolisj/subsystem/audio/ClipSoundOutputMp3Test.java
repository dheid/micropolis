package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Decoding an MP3 file takes too long for the thread that asks for the sound. */
class ClipSoundOutputMp3Test {
  private final List<Runnable> handedOver = new ArrayList<>();
  private final ClipSoundOutput output = new ClipSoundOutput(handedOver::add);

  @Test
  void decodesAnMp3FileOffTheCallingThread() {
    output.play(Tones.url("effect.mp3"));

    assertThat(handedOver).hasSize(1);
  }
}
