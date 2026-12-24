package micropolisj.gameplay;

import java.util.random.RandomGenerator;
import micropolisj.foundation.map.TileConstants;

/** The parts of an empty, flat city with plenty of money, for tests that script the dice. */
public final class FlatParts {

  private static final int FUNDS = 1_000_000;

  private FlatParts() {}

  /** Parts that draw all their random numbers from the given generator. */
  public static CityParts drawing(RandomGenerator random) {
    CityParts parts = new CityParts(random);
    CityMap map = parts.getMap();
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        map.setTile(x, y, TileConstants.DIRT);
      }
    }
    parts.getFinances().getBudget().setTotalFunds(FUNDS);
    return parts;
  }

  /** Lets the city of the parts stand at the given time in weeks. */
  public static void atTime(CityParts parts, int cityTime) {
    parts.getClock().setCityTime(cityTime);
  }
}
