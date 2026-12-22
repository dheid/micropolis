package micropolisj.presentation.client.maplook.motion.curve;

import micropolisj.foundation.view.SpriteKind;

/**
 * The pictures of the sprites that show where they head: frames 1 to 8 are north, north-east and so
 * on clockwise. Angles are whole degrees clockwise from north.
 */
final class SpriteHeadings {
  private static final int HEADINGS = 8;
  private static final int DEGREES_PER_HEADING = 45;
  private static final int FULL_TURN = 360;
  private static final int HALF_TURN = 180;

  /** The airplane takes off through the frames 11 to 9, heading east. */
  private static final int FIRST_TAKE_OFF_FRAME = 11;

  private static final int LAST_TAKE_OFF_FRAME = 9;
  private static final int TAKE_OFF_DEGREES = 90;

  private SpriteHeadings() {}

  static boolean isTurning(SpriteKind kind) {
    return switch (kind) {
      case AIR, COP, SHI -> true;
      case TRA, GOD, TOR, EXP, BUS -> false;
    };
  }

  static boolean isTakeOff(SpriteKind kind, int frame) {
    return kind == SpriteKind.AIR && frame >= LAST_TAKE_OFF_FRAME && frame <= FIRST_TAKE_OFF_FRAME;
  }

  static int degreesOf(SpriteKind kind, int frame) {
    return isTakeOff(kind, frame) ? TAKE_OFF_DEGREES : (frame - 1) * DEGREES_PER_HEADING;
  }

  /**
   * The angle of the direction {@code degrees} that is nearest to {@code previous}, so that a turn
   * from north-west to north goes the short way.
   */
  static int unwrapped(int previous, int degrees) {
    return previous + Math.floorMod(degrees - previous + HALF_TURN, FULL_TURN) - HALF_TURN;
  }

  /** The picture of the heading nearest to {@code degrees}. */
  static int frameOf(float degrees) {
    return Math.floorMod(Math.round(degrees / DEGREES_PER_HEADING), HEADINGS) + 1;
  }

  /** What is left of {@code degrees} beyond the heading of its picture. */
  static float turnOf(float degrees) {
    return degrees - Math.round(degrees / DEGREES_PER_HEADING) * DEGREES_PER_HEADING;
  }
}
