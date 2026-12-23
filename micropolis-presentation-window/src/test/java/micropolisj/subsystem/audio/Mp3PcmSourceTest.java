package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class Mp3PcmSourceTest {

  @TempDir private Path folder;

  private static URL tone(String name) {
    return Tones.url(name);
  }

  /** All frames of the file, two samples each. */
  private static float[] decode(URL file) throws IOException {
    float[] samples = new float[200_000];
    int frames = 0;
    try (Mp3PcmSource source = Mp3PcmSource.open(file)) {
      for (int count = 0; count >= 0; count = source.read(samples, frames, 1000)) {
        frames += count;
      }
    }
    return Arrays.copyOf(samples, frames * 2);
  }

  private static double peak(float... samples) {
    double peak = 0;
    for (float sample : samples) {
      peak = Math.max(peak, Math.abs(sample));
    }
    return peak;
  }

  @Test
  void decodesTheWholeTone() throws IOException {
    // a second, with the silence that MP3 adds at both ends
    assertThat(decode(tone("tone.mp3")).length / 2).isBetween(48_000, 51_000);
  }

  @Test
  void decodesTheToneAtItsLevel() throws IOException {
    // ffmpeg writes its sine at an eighth of full scale and takes 3 dB off to make it stereo
    assertThat(peak(decode(tone("tone.mp3")))).isCloseTo(0.125 / Math.sqrt(2), within(0.003));
  }

  @Test
  void playsAMonoFileOnBothSides() throws IOException {
    float[] samples = decode(tone("mono.mp3"));

    assertThat(samples[20_001]).isNotZero().isEqualTo(samples[20_000]);
  }

  @Test
  void refusesAnotherSampleRate() {
    assertThatThrownBy(() -> Mp3PcmSource.open(tone("tone-44100.mp3")))
        .isInstanceOf(IOException.class)
        .hasMessageContaining("44100");
  }

  @Test
  void refusesAFileWithoutMp3() throws IOException {
    Path file = Files.writeString(folder.resolve("text.mp3"), "no music", StandardCharsets.UTF_8);

    assertThatThrownBy(() -> Mp3PcmSource.open(file.toUri().toURL()))
        .isInstanceOf(IOException.class);
  }

  @Test
  void endsATruncatedFileWhereItBreaksOff() throws IOException {
    byte[] bytes = Tones.bytes("tone.mp3");
    Path file = Files.write(folder.resolve("half.mp3"), Arrays.copyOf(bytes, bytes.length / 2));

    assertThat(decode(file.toUri().toURL()).length / 2).isBetween(15_000, 30_000);
  }
}
