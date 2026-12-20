package micropolisj.presentation.client.maplook;

import micropolisj.foundation.view.SpriteKind;

/** How high a sprite is above the ground, so that the map can draw its shadow. */
public final class SpriteAltitude {
  private static final int HELICOPTER = 8;
  private static final int CRUISING_AIRPLANE = 12;
  private static final int LAST_FLYING_FRAME = 8;

  /** The airplane takes off through these frames, the first one right above the ground. */
  private static final int FIRST_TAKE_OFF_FRAME = 11;

  private static final int LAST_TAKE_OFF_FRAME = 9;
  private static final int CLIMB_PER_FRAME = 3;

  /** The scale of a sprite at the largest altitude this class knows. */
  public static final float HIGHEST_SCALE = 1.25f;

  private SpriteAltitude() {}

  /**
   * How much larger a sprite at {@code altitude} looks than on the ground, because it is nearer to
   * the eye: 1 on the ground, rising linearly to {@link #HIGHEST_SCALE} at the cruising height of
   * the airplane, the highest one, and never more.
   */
  public static float scaleOf(float altitude) {
    float share = Math.max(0f, Math.min(1f, altitude / CRUISING_AIRPLANE));
    return 1f + (HIGHEST_SCALE - 1f) * share;
  }

  /**
   * The height of the sprite of {@code kind} showing {@code frame} in sprite units, sixteen to a
   * tile; 0 for a sprite on the ground.
   */
  public static int altitudeOf(SpriteKind kind, int frame) {
    return switch (kind) {
      case COP -> HELICOPTER;
      case AIR -> airplane(frame);
      case TRA, SHI, GOD, TOR, EXP, BUS -> 0;
    };
  }

  private static int airplane(int frame) {
    if (frame >= 1 && frame <= LAST_FLYING_FRAME) {
      return CRUISING_AIRPLANE;
    }
    if (frame >= LAST_TAKE_OFF_FRAME && frame <= FIRST_TAKE_OFF_FRAME) {
      return (FIRST_TAKE_OFF_FRAME - frame + 1) * CLIMB_PER_FRAME;
    }
    return 0;
  }
}
