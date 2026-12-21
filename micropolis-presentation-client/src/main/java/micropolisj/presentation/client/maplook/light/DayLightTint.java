package micropolisj.presentation.client.maplook.light;

import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.maplook.TileTint;

/** The colors of two tints mixed channel by channel, {@code toPermille} of them from {@code to}. */
@RequiredArgsConstructor
final class DayLightTint implements TileTint {
  private static final int WHOLE = 1000;

  private final TileTint from;
  private final TileTint to;
  private final int toPermille;

  @Override
  public int colorOf(int cell, int argb) {
    int before = from.colorOf(cell, argb);
    int after = to.colorOf(cell, argb);
    return (before & 0xFF000000)
        | (mixed(before >> 16, after >> 16) << 16)
        | (mixed(before >> 8, after >> 8) << 8)
        | mixed(before, after);
  }

  private int mixed(int before, int after) {
    return ((before & 0xFF) * (WHOLE - toPermille) + (after & 0xFF) * toPermille) / WHOLE;
  }
}
