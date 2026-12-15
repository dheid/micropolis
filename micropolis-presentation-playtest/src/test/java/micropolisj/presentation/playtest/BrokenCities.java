package micropolisj.presentation.playtest;

import java.util.Random;
import micropolisj.gameplay.City;

/** Cities for the tests of the checks. */
public final class BrokenCities {

  private BrokenCities() {}

  public static City empty() {
    City city = new City(new Random(1));
    city.getBudget().setTotalFunds(20_000);
    return city;
  }
}
