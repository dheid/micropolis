package micropolisj.gameplay.sprite;

import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;

/**
 * Which way a monster turns. Its headings are north-east, south-east, south-west and north-west (0
 * to 3), the turning frames between them north, east, south and west (0 to 3). The original draws
 * every choice at random, a purposeful monster takes the one that leads to its target.
 */
@RequiredArgsConstructor
final class MonsterTurns {
  private static final int HEADINGS = 4;
  private static final int QUARTER_RIGHT = 1;
  private static final int QUARTER_LEFT = HEADINGS - 1;

  /** The turning frames to the left and to the right of each heading. */
  private static final int[] LEFT = {0, 1, 2, 3};

  private static final int[] RIGHT = {1, 2, 3, 0};

  /** The walking frames clockwise and counterclockwise of each turning frame. */
  private static final int[] CLOCKWISE = {2, 5, 8, 11};

  private static final int[] COUNTERCLOCKWISE = {11, 2, 5, 8};

  private final RandomGenerator random;

  /** The turning frame that begins a turn; a purposeful monster takes the shorter way round. */
  int sideOf(int heading, int wanted, boolean purposeful) {
    if (purposeful) {
      int quartersRight = Math.floorMod(wanted - heading, HEADINGS);
      if (quartersRight == QUARTER_RIGHT) {
        return RIGHT[heading];
      }
      if (quartersRight == QUARTER_LEFT) {
        return LEFT[heading];
      }
    }
    return random.nextInt(2) == 0 ? LEFT[heading] : RIGHT[heading];
  }

  /**
   * The walking frame that ends the turn of a turning frame; for a purposeful monster the one
   * nearer to the wanted heading (their distances always differ).
   */
  int endOf(int turning, int wanted, boolean purposeful) {
    boolean clockwise =
        purposeful
            ? Math.floorMod(wanted - turning, HEADINGS) < HEADINGS / 2
            : random.nextInt(2) == 0;
    return clockwise ? CLOCKWISE[turning] : COUNTERCLOCKWISE[turning];
  }
}
