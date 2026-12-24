package micropolisj.subsystem.audio.sample;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** {@code effect.mp3} is a cosine of three seconds that repeats itself every tenth of a second. */
class LoopFileTest {
  private static final int TENTH = 4800;

  private static short[] loop() throws IOException {
    return LoopFile.decode(Tones.url("effect.mp3"));
  }

  private static int step(int from, int to) throws IOException {
    short[] samples = loop();
    return Math.abs(samples[2 * to] - samples[2 * from]);
  }

  @Test
  void leavesOutTheRunInAndTheRunOut() throws IOException {
    assertThat(loop().length / StereoAudio.CHANNELS).isEqualTo(28 * TENTH);
  }

  @Test
  void hasNoJumpWhereItIsRepeated() throws IOException {
    int frames = loop().length / StereoAudio.CHANNELS;

    // a cosine of 440 Hz at half of full scale steps by at most 944 from frame to frame
    assertThat(step(frames - 1, 0)).isLessThan(100);
  }

  @Test
  void beginsATenthOfASecondAfterTheStartOfTheSound() throws IOException {
    float[] sound = Mp3Effect.decode(Tones.url("effect.mp3"));

    assertThat((int) loop()[27 * 2]).isEqualTo(Math.round(sound[(TENTH + 27) * 2] * 32_767));
  }

  @Test
  void refusesAFileThatIsShorterThanItsRunInAndRunOut(@TempDir Path folder) throws IOException {
    Path beginning = folder.resolve("short.mp3");
    try (InputStream file = Tones.url("effect.mp3").openStream()) {
      Files.write(beginning, file.readNBytes(800));
    }

    assertThatThrownBy(() -> LoopFile.decode(beginning.toUri().toURL()))
        .isInstanceOf(IOException.class);
  }
}
