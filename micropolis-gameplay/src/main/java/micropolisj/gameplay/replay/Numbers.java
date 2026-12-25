package micropolisj.gameplay.replay;

import java.nio.ByteBuffer;

/** Numbers of variable length: seven bits to a byte, the lowest first. */
final class Numbers {

  private static final int BITS = 7;

  private Numbers() {}

  /**
   * The next number, which is not negative.
   *
   * @throws IllegalArgumentException if it does not fit into 63 bits
   */
  static long read(ByteBuffer content) {
    long value = 0;
    for (int shift = 0; shift < Long.SIZE - 1; shift += BITS) {
      int next = content.get();
      value |= (long) (next & 0x7F) << shift;
      if (next >= 0) {
        return value;
      }
    }
    throw new IllegalArgumentException("a number without an end");
  }

  /** The number that may be negative, of the form {@code RunWriting} gives such numbers. */
  static long signed(long value) {
    return (value >>> 1) ^ -(value & 1);
  }
}
