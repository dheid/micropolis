package micropolisj.presentation.client.maplook.light;

import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.maplook.TileTint;

/** Multiplies the channels of every pixel by a factor in permille, like light of another color. */
@RequiredArgsConstructor
final class ColorWash implements TileTint {
  private static final int WHOLE = 1000;

  private final int redPermille;
  private final int greenPermille;
  private final int bluePermille;

  @Override
  public int colorOf(int cell, int argb) {
    return (argb & 0xFF000000)
        | (scaled(argb >> 16, redPermille) << 16)
        | (scaled(argb >> 8, greenPermille) << 8)
        | scaled(argb, bluePermille);
  }

  private static int scaled(int channel, int permille) {
    return (channel & 0xFF) * permille / WHOLE;
  }
}
