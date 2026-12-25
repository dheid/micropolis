package micropolisj.gameplay.replay;

import java.nio.ByteBuffer;
import java.util.Arrays;

/** Numbers read from the bytes of a fuzz test, zeros once they are used up. */
final class FuzzedBytes {

  private final ByteBuffer bytes;

  FuzzedBytes(byte[] content) {
    bytes = ByteBuffer.wrap(Arrays.copyOf(content, content.length + Long.BYTES));
  }

  /** Mostly a small number, sometimes any number at all. */
  int anyInt(int bound) {
    int kind = below(16);
    return kind == 0 ? bytes.hasRemaining() ? (int) number() : -1 : below(bound) - kind / 15;
  }

  long frames() {
    return below(32) == 0 ? number() & Long.MAX_VALUE : below(1024);
  }

  double share() {
    return below(16) == 0 ? Double.longBitsToDouble(number()) : below(101) / 100.0;
  }

  boolean flag() {
    return below(2) == 1;
  }

  @SafeVarargs
  final <T> T pick(T... values) {
    return values[below(values.length)];
  }

  int below(int bound) {
    if (bytes.remaining() < Short.BYTES) {
      return 0;
    }
    return Short.toUnsignedInt(bytes.getShort()) % bound;
  }

  long number() {
    return bytes.remaining() < Long.BYTES ? 0 : bytes.getLong();
  }
}
