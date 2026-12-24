package micropolisj.subsystem.audio;

import java.util.function.IntToDoubleFunction;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.subsystem.audio.sample.PcmSource;

/** A signal made in the test: each channel is a function of the frame. */
@RequiredArgsConstructor
final class SignalSource implements PcmSource {

  private final int length;
  private final IntToDoubleFunction left;
  private final IntToDoubleFunction right;
  private int position;
  @Getter private boolean closed;

  static SignalSource constant(int length, double value) {
    return new SignalSource(length, frame -> value, frame -> value);
  }

  @Override
  public int read(float[] target, int offset, int frames) {
    if (position == length) {
      return -1;
    }
    int count = Math.min(frames, length - position);
    for (int i = 0; i < count; i++) {
      target[(offset + i) * 2] = (float) left.applyAsDouble(position);
      target[(offset + i) * 2 + 1] = (float) right.applyAsDouble(position);
      position++;
    }
    return count;
  }

  @Override
  public void close() {
    closed = true;
  }
}
