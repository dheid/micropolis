package micropolisj.playtest;

import java.util.Random;
import micropolisj.engine.Micropolis;

/** Cities for the tests of the checks. */
public final class BrokenCities {

  private BrokenCities() {}

  public static Micropolis empty() {
    Micropolis city = new Micropolis(new Random(1));
    city.getBudget().setTotalFunds(20_000);
    return city;
  }
}
