package micropolisj.gameplay.sprite;

import java.util.random.RandomGenerator;

/** How ships, trains and aircraft choose their way with the rule of steady courses. */
final class Courses {
  /** The tangent of the angle (35 degrees) up to which an aircraft keeps its heading, in tenths. */
  private static final int KEPT_TANGENT_TENTHS = 7;

  private static final int TENTHS = 10;

  private static final int EIGHTHS_TO_HALF_TURN = 4;

  private static final int HEADINGS = 8;
  private static final int TRACKS = 4;
  private static final int TRACK_LEFT = TRACKS - 1;

  private Courses() {}

  /**
   * Whether an aircraft that moves by the given step heads well enough for a target this far away.
   * Its eight headings are 45 degrees apart, so with a limit of half of that it would swing between
   * two of them all the way.
   */
  static boolean isGoodFor(int stepX, int stepY, int targetX, int targetY) {
    int ahead = stepX * targetX + stepY * targetY;
    int aside = Math.abs(stepX * targetY - stepY * targetX);
    return ahead > 0 && aside * TENTHS <= ahead * KEPT_TANGENT_TENTHS;
  }

  /** The eight headings (1 to 8), the one with the smallest turn first, the sides at random. */
  static int[] bySmallestTurn(int heading, RandomGenerator random) {
    int side = random.nextInt(2) == 0 ? 1 : -1;
    int[] order = new int[HEADINGS];
    order[0] = heading;
    for (int eighths = 1; eighths <= EIGHTHS_TO_HALF_TURN; eighths++) {
      order[2 * eighths - 1] = turned(heading, side * eighths);
      if (eighths < EIGHTHS_TO_HALF_TURN) {
        order[2 * eighths] = turned(heading, -side * eighths);
      }
    }
    return order;
  }

  /**
   * The four directions of a track (0 to 3) in the order in which a train tries them: every second
   * time straight on first, otherwise left or right first, each as often.
   */
  static int[] ofTrain(int direction, RandomGenerator random) {
    int draw = random.nextInt(TRACKS);
    int side = draw % 2 == 0 ? 1 : TRACK_LEFT;
    int first = (direction + side) % TRACKS;
    int second = (first + 2) % TRACKS;
    int back = (direction + 2) % TRACKS;
    return draw < 2
        ? new int[] {direction, first, second, back}
        : new int[] {first, direction, second, back};
  }

  private static int turned(int heading, int eighths) {
    return Math.floorMod(heading - 1 + eighths, HEADINGS) + 1;
  }
}
