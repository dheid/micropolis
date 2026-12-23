package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PcmEncoderTest {

  private static byte[] encode(int bytesPerSample, float... samples) {
    byte[] bytes = new byte[samples.length * bytesPerSample];
    new PcmEncoder(bytesPerSample).encode(samples, bytes);
    return bytes;
  }

  @Test
  void writes24BitsLittleEndian() {
    assertThat(encode(3, 1f, -1f)).containsExactly(0xff, 0xff, 0x7f, 0x01, 0x00, 0x80);
  }

  @Test
  void writes16BitsLittleEndian() {
    assertThat(encode(2, 0.5f)).containsExactly(0x00, 0x40);
  }

  @Test
  void cutsOffWhatTwoPiecesAddUpBeyondFullScale() {
    assertThat(encode(2, 1.4f, -1.4f)).containsExactly(0xff, 0x7f, 0x01, 0x80);
  }
}
