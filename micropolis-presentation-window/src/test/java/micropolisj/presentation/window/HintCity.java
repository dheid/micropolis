package micropolisj.presentation.window;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;

/** A modern city with something a hint explains: homes without power. */
final class HintCity {
  private static final int FRAMES_OF_SOME_MONTHS = 400;
  private static final int FUNDS = 20_000;

  private HintCity() {}

  static City withDarkHomes() {
    City city = new City(new Random(1));
    city.getSettings().setMode(GameMode.MODERN);
    city.getBudget().setTotalFunds(FUNDS);
    MicropolisTool.RESIDENTIAL.beginStroke(city.getToolTarget(), 15, 8).apply();
    return city;
  }

  static void run(City city) {
    for (int i = 0; i < FRAMES_OF_SOME_MONTHS; i++) {
      city.getSimulation().step().animate();
    }
  }
}
