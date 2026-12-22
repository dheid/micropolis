package micropolisj.presentation.client.maplook.motion.curve;

import micropolisj.foundation.view.SpriteKind;

/**
 * Over how many steps the course of a sprite is averaged, per kind. A longer window gives a wider
 * curve but draws the sprite farther behind its place in the simulation.
 */
final class SmoothingWindows {
  /** No smoothing: the sprite is drawn exactly as it glides between two steps. */
  static final int NONE = 1;

  /** An airplane is fast and far above the ground, so it may fly wide curves. */
  private static final int AIRPLANE = 6;

  private static final int HELICOPTER = 5;

  /** A ship must not leave the channel, so its curves are tighter. */
  private static final int SHIP = 4;

  /** The rails bend within one tile. */
  private static final int TRAIN = 2;

  /** The random jitter of a tornado becomes a sway. */
  private static final int TORNADO = 8;

  private SmoothingWindows() {}

  static int windowOf(SpriteKind kind) {
    return switch (kind) {
      case AIR -> AIRPLANE;
      case COP -> HELICOPTER;
      case SHI -> SHIP;
      case TRA -> TRAIN;
      case TOR -> TORNADO;
      // the monster must stand on what it tramples, and explosions and buses on their place
      case GOD, EXP, BUS -> NONE;
    };
  }
}
