package micropolisj.presentation.client.maplook;

/**
 * The smoke that stands still over a working chimney where the moving smoke of the chimneys does
 * not run, so that a player sees that industry works and pollutes on every computer: three soft
 * round puffs above the mouth, drifting with the wind, growing and fading upward. It belongs to the
 * pictures of the modern mode, whose own frames show no smoke; the classic ones do.
 */
public final class StillPlume {
  /** The color of the smoke of the chimneys, red, green and blue, moving or still. */
  public static final int RGB = 0xD2D2D2;

  /** The puffs from the lowest to the highest; the mouth is at (0.5, 0.375). */
  private static final PlumePuff[] PUFFS = {
    new PlumePuff(0.52f, 0.22f, 0.32f, 220),
    new PlumePuff(0.64f, -0.08f, 0.46f, 175),
    new PlumePuff(0.82f, -0.46f, 0.62f, 125)
  };

  private StillPlume() {}

  /** The number of puffs. */
  public static int size() {
    return PUFFS.length;
  }

  /** The puff at {@code index}, from the lowest upward; by index, so that nothing is allocated. */
  public static PlumePuff puff(int index) {
    return PUFFS[index];
  }

  /** Checks whether the maps drawn from {@code set} need the plume, at any resolution of it. */
  public static boolean belongsTo(GraphicsSet set) {
    return set.folder().equals(GraphicsSet.modern().folder());
  }
}
