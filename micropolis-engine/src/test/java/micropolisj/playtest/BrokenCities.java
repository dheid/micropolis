package micropolisj.playtest;

import java.util.Random;
import micropolisj.engine.Micropolis;

/** Cities for the tests of the checks. */
final class BrokenCities {

  private BrokenCities() {}

  static Micropolis empty() {
    Micropolis city = new Micropolis(new Random(1));
    city.setFunds(20_000);
    return city;
  }
}
