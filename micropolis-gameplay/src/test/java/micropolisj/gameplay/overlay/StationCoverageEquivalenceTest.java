package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/**
 * Two equal cities, one of which is told before every step that its whole map changed, so that it
 * searches the roads anew at every spreading.
 */
class StationCoverageEquivalenceTest {

  private static final int TICKS = 300 * 16;

  /** How long the road is cut and then whole again, in steps. */
  private static final int CUT_EVERY = 640;

  private final CityParts remembering = TownFixture.flatParts(11);
  private final CityParts searching = TownFixture.flatParts(11);
  private final City rememberingCity = townWithStations(remembering);
  private final City searchingCity = townWithStations(searching);

  private static City townWithStations(CityParts parts) {
    City city = TownFixture.buildTown(new City(parts));
    city.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.FIRE, 30, 19);
    TownFixture.buildOk(city, MicropolisTool.POLICE, 45, 19);
    for (int x = 23; x < 46; x++) {
      TownFixture.build(city, MicropolisTool.WIRE, x, 17);
    }
    return city;
  }

  /** The road between the stations is cut and mended again, and a second fire station comes. */
  private static void change(City city, int tick) {
    if (tick % CUT_EVERY == CUT_EVERY / 2) {
      TownFixture.build(city, MicropolisTool.BULLDOZER, 37, 21);
    } else if (tick % CUT_EVERY == 0) {
      TownFixture.build(city, MicropolisTool.ROADS, 37, 21);
    } else if (tick == TICKS / 2) {
      TownFixture.build(city, MicropolisTool.FIRE, 55, 19);
    }
  }

  private static boolean differ(OverlayView first, OverlayView second, City city) {
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      for (int x = 0; x < city.getCityMap().getWidth(); x++) {
        if (first.valueAt(x, y) != second.valueAt(x, y)) {
          return true;
        }
      }
    }
    return false;
  }

  private List<Integer> differingTicks() {
    List<Integer> ticks = new ArrayList<>();
    for (int tick = 0; tick < TICKS; tick++) {
      change(rememberingCity, tick);
      change(searchingCity, tick);
      searching.getMapEvents().wholeMapChanged();
      TownFixture.tick(rememberingCity, 1);
      TownFixture.tick(searchingCity, 1);
      if (differ(fire(remembering), fire(searching), rememberingCity)
          || differ(police(remembering), police(searching), rememberingCity)) {
        ticks.add(tick);
      }
    }
    return ticks;
  }

  private static OverlayView fire(CityParts parts) {
    return parts.getScans().getFireCoverage().getCoverage();
  }

  private static OverlayView police(CityParts parts) {
    return parts.getScans().getPoliceCoverage().getCoverage();
  }

  @Test
  void rememberingTheSearchChangesNoCoverage() {
    assertThat(differingTicks()).isEmpty();
  }
}
