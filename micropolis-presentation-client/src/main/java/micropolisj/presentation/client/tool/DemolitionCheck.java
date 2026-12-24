package micropolisj.presentation.client.tool;

import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.client.prompt.DemolitionWarning;

/**
 * Tells how many zones would lose their power with a stroke, by applying it to a copy of the played
 * city in which the power flows at once; the played city and its generator stay as they are.
 *
 * <p>The copy plays by the rules of the city, so the answer also depends on how they share the
 * power ({@code SEPARATE_POWER_GRIDS}, {@code NEAREST_POWER_FIRST}). It is 0 if the city cannot pay
 * for the stroke, and in the classic mode, for which no copy is made.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class DemolitionCheck {
  private final Supplier<City> played;

  /** What to tell the player before the stroke, if the player may take strokes back or not. */
  public DemolitionWarning warningFor(ToolStroke stroke, boolean undoAllowed) {
    boolean modern = played.get().getSettings().getOptions().mode() != GameMode.CLASSIC;
    return new DemolitionWarning(
        zonesLosingPower(stroke), undoAllowed && modern, !stroke.demolishesLargeBuilding());
  }

  /** The zones that have power now and are still there, but without power, after the stroke. */
  public int zonesLosingPower(ToolStroke stroke) {
    City city = played.get();
    if (city.getSettings().getOptions().mode() == GameMode.CLASSIC) {
      return 0;
    }
    City copy = copyOf(city);
    copy.getSettings().switchRule(CityRule.POWER_FLOWS_AT_ONCE, /* on= */ true);
    // the power bits of a file may be out of date, so distribute before looking at them
    copy.getToolTarget().gridChanged();
    CityMap map = copy.getCityMap();
    List<CityLocation> lit = poweredZones(map);
    repeat(stroke, copy);
    return (int)
        lit.stream()
            .filter(zone -> isZoneCenter(map.getTile(zone.getX(), zone.getY())))
            .filter(zone -> !map.isTilePowered(zone.getX(), zone.getY()))
            .count();
  }

  private static City copyOf(City city) {
    City copy = new City(new Random(0));
    try {
      copy.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read a copy of the played city", e);
    }
    return copy;
  }

  private static List<CityLocation> poweredZones(CityMap map) {
    List<CityLocation> zones = new ArrayList<>();
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        if (isZoneCenter(map.getTile(x, y)) && map.isTilePowered(x, y)) {
          zones.add(new CityLocation(x, y));
        }
      }
    }
    return zones;
  }

  private static void repeat(ToolStroke stroke, City copy) {
    ToolStroke repeated =
        stroke.getTool().beginStroke(copy.getToolTarget(), stroke.getXpos(), stroke.getYpos());
    repeated.setStraight(stroke.isStraight());
    repeated.dragTo(stroke.getXdest(), stroke.getYdest());
    repeated.apply();
  }
}
