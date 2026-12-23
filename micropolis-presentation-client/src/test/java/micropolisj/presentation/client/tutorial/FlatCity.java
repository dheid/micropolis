package micropolisj.presentation.client.tutorial;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;

/** A modern city on bare land with money enough for any lesson. */
public final class FlatCity {
  private static final int FUNDS = 20_000;

  private FlatCity() {}

  public static City create() {
    City city = new City(new Random(1));
    for (int x = 0; x < city.getCityMap().getWidth(); x++) {
      for (int y = 0; y < city.getCityMap().getHeight(); y++) {
        city.getCityMap().setTile(x, y, (char) 0);
      }
    }
    city.getSettings().setMode(GameMode.MODERN);
    city.getBudget().setTotalFunds(FUNDS);
    return city;
  }
}
