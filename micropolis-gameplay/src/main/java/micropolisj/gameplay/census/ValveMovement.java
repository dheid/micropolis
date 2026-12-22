package micropolisj.gameplay.census;

/** How one demand valve moves with the market and the taxes. */
final class ValveMovement {

  /** How fast the demand follows the ratio of projected to present population. */
  private static final int VALVE_SPEED = 600;

  private static final double MAX_RATIO = 2.0;

  /**
   * How many times as fast a demand moves on its way back to 0, so that a player who removes its
   * cause sees it happen within months instead of years.
   */
  private static final int TURN_SPEED = 3;

  private ValveMovement() {}

  /**
   * As {@link #moved}, but a change that leads back towards 0 is {@link #TURN_SPEED} times as large
   * and ends at 0.
   */
  static int turned(int valve, double ratio, int taxBonus) {
    double push = marketPush(ratio) + taxBonus;
    if (valve < 0 && push > 0) {
      return (int) Math.min(0, valve + TURN_SPEED * push);
    }
    if (valve > 0 && push < 0) {
      return (int) Math.max(0, valve + TURN_SPEED * push);
    }
    return moved(valve, ratio, taxBonus);
  }

  /** The fraction is cut off from the new valve, not from its change, as in the original. */
  static int moved(int valve, double ratio, int taxBonus) {
    return (int) (valve + marketPush(ratio) + taxBonus);
  }

  /** How far the market alone moves a valve, negative where it pulls the demand down. */
  static double marketPush(double ratio) {
    return (Math.min(MAX_RATIO, ratio) - 1) * VALVE_SPEED;
  }
}
