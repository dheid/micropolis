package micropolisj.presentation.client.hint;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.client.notification.NotificationBoard;

/** A flat modern city, what is built in it for the hints, and its notices. */
final class HintSite {
  private static final int FUNDS = 20_000;

  private HintSite() {}

  static City flatCity() {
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

  static NotificationBoard boardOf(City city) {
    return new NotificationBoard(
        city.getMapSource(), rule -> false, () -> city.getSettings().getOptions().mode());
  }

  /** A residential zone around 15, 8, which has no power and no road yet. */
  static void buildHomes(City city) {
    build(city, MicropolisTool.RESIDENTIAL, 15, 8, 15);
  }

  /** A power plant and the line from it to the homes. */
  static void buildPower(City city) {
    build(city, MicropolisTool.POWERPLANT, 10, 10, 10);
    build(city, MicropolisTool.WIRE, 13, 9, 13);
  }

  static void buildRoad(City city) {
    build(city, MicropolisTool.ROADS, 13, 6, 17);
  }

  static void buildRails(City city) {
    build(city, MicropolisTool.RAIL, 30, 30, 36);
  }

  private static void build(City city, MicropolisTool tool, int x, int y, int lastX) {
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), x, y);
    if (lastX != x) {
      stroke.dragTo(lastX, y);
    }
    stroke.apply();
  }

  static WatchedCity watched(City city) {
    return new WatchedCity(
        city.getCityMap(),
        city.getZoneQuery(),
        () -> city.getBudget().getTotalFunds(),
        () -> city.getSimulation().time().getCityTime(),
        () -> city.getCensus().getTrips().getTripsWithoutDestination(),
        () -> city.getSettings().getOptions(),
        city.getCityEvents());
  }
}
