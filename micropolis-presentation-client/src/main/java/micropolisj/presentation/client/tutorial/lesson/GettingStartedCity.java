package micropolisj.presentation.client.tutorial.lesson;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;

/**
 * The city of the first lesson: always the same map, with much flat land in its middle, and the
 * settings the lesson counts on.
 */
public final class GettingStartedCity {
  /** The seed of the map: flat land in the middle, a river and woods around it. */
  private static final long SEED = 2797;

  private GettingStartedCity() {}

  /**
   * Turns {@code empty} into the city of the lesson, whatever it was set to: the modern mode with
   * all its rules, the easy level with its starting funds and no disasters.
   */
  public static void found(City empty) {
    new MapGenerator(empty.getCityMap(), empty.getRandom(), empty.getMapEvents())
        .generateNewCity(SEED);
    empty.getSettings().setMode(GameMode.MODERN);
    empty.getSettings().setGameLevel(GameLevel.MIN_LEVEL);
    empty.getBudget().setTotalFunds(GameLevel.getStartingFunds(GameLevel.MIN_LEVEL));
    if (!empty.getSettings().getOptions().noDisasters()) {
      empty.getSettings().toggleDisasters();
    }
  }

  /** The middle of the flat land, which the map view should show when the lesson starts. */
  public static CityLocation startPlace() {
    return new CityLocation(60, 50);
  }
}
