package micropolisj.presentation.client.maplook.motion.curve;

import micropolisj.foundation.view.SpriteKind;

/**
 * Over how many steps the course of a sprite is averaged, per kind. A longer window gives a wider
 * curve but draws the sprite farther behind its place in the simulation.
 */
final class SmoothingWindows {
  /** No smoothing: the sprite is drawn exactly as it glides between two steps. */
  static final int NONE = 1;

  /**
   * An airplane is fast and far above the ground, so it may fly wide curves. It can turn every five
   * steps, so two turns, a swing to another heading and back, even out.
   */
  private static final int AIRPLANE = 10;

  private static final int HELICOPTER = 5;

  /** A ship must not leave the channel, so its curves are tighter. */
  private static final int SHIP = 4;

  /** The rails bend within one tile. */
  private static final int TRAIN = 2;

  /** The random jitter of a tornado becomes a sway. */
  private static final int TORNADO = 8;

  /** Three of the times after which an airplane and a helicopter can turn again. */
  private static final int AIRPLANE_SWING = 15;

  private static final int HELICOPTER_SWING = 9;

  private SmoothingWindows() {}

  /** For how many steps an aircraft swings to another heading at most; 0 for other sprites. */
  static int longestSwingOf(SpriteKind kind) {
    return switch (kind) {
      case AIR -> AIRPLANE_SWING;
      case COP -> HELICOPTER_SWING;
      case SHI, TRA, TOR, GOD, EXP, BUS -> 0;
    };
  }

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
