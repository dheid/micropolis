package micropolisj.gameplay;

import static com.google.common.base.Preconditions.checkState;
import static micropolisj.foundation.map.TileConstants.HROADPOWER;
import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.LVPOWER;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.VROADPOWER;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.building.TerrainBehavior;
import micropolisj.gameplay.building.TerrainKind;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Roads and rails under power lines decay in the modern mode only. */
class PowerCrossingDecayTest {

  private static final int TRIES = 50_000;
  private static final int X = 70;
  private static final int Y = 70;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  /** A town whose road budget is cut to zero and then collected, so roads are unfunded. */
  private void cutRoadFunding() {
    TownFixture.buildTown(city);
    city.getBudget().setRoadPercent(0.0);
    TownFixture.tick(city, 3000);
    checkState(city.getBudget().getRoadEffect() < 30, "the roads are still funded");
  }

  /** Processes the tile until it is the expected one or the tries are used up. */
  private int decayed(TerrainKind kind, int tile, int expected) {
    parts.getMap().setTile(X, Y, (char) tile);
    TerrainBehavior behavior = new TerrainBehavior(parts, kind);
    for (int i = 0; i < TRIES && parts.getMap().getTile(X, Y) != expected; i++) {
      behavior.processTile(X, Y);
    }
    return parts.getMap().getTile(X, Y);
  }

  @ParameterizedTest
  @CsvSource({
    "ROAD, 77, 211", // HROADPOWER
    "ROAD, 78, 210", // VROADPOWER
    "ROAD, 93, 211", // HROADPOWER with light traffic
    "ROAD, 206, 210", // VROADPOWER with heavy traffic
    "ROAD, 1131, 211", // WIDE_HROADPOWER
    "ROAD, 1132, 210", // WIDE_VROADPOWER
    "RAIL, 221, 211", // RAILHPOWERV
    "RAIL, 222, 210" // RAILVPOWERH
  })
  void crossingDecaysToThePowerLineThatCrossedIt(TerrainKind kind, int crossing, int line) {
    city.getSettings().setMode(GameMode.MODERN);
    cutRoadFunding();

    assertThat(decayed(kind, crossing, line)).isEqualTo(line);
  }

  @Test
  void crossingStaysInTheClassicMode() {
    cutRoadFunding();

    assertThat(decayed(TerrainKind.ROAD, HROADPOWER, LVPOWER)).isEqualTo(HROADPOWER);
  }

  @Test
  void crossingStaysWithTheRuleSwitchedOff() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.DECAYING_POWER_CROSSINGS, /* on= */ false);
    cutRoadFunding();

    assertThat(decayed(TerrainKind.ROAD, HROADPOWER, LVPOWER)).isEqualTo(HROADPOWER);
  }

  @Test
  void roadWithoutPowerLineStillBecomesRubble() {
    city.getSettings().setMode(GameMode.MODERN);
    cutRoadFunding();
    parts.getMap().setTile(X, Y, ROADS);
    TerrainBehavior behavior = new TerrainBehavior(parts, TerrainKind.ROAD);
    for (int i = 0; i < TRIES; i++) {
      behavior.processTile(X, Y);
    }

    assertThat((int) parts.getMap().getTile(X, Y)).isBetween((int) RUBBLE, RUBBLE + 3);
  }

  @Test
  void powerStillPassesTheDecayedCrossing() {
    city.getSettings().setMode(GameMode.MODERN);
    // the test gives the capacity and lists a plant that is not on the map
    city.getSettings().switchRule(CityRule.SEPARATE_POWER_GRIDS, /* on= */ false);
    cutRoadFunding();
    PowerGrid grid =
        new PowerGrid(
            parts.getMap(), parts.getCensus(), parts.getCityEvents(), parts.getSettings());
    parts.getMap().setTile(X - 1, Y, LHPOWER);
    parts.getMap().setTile(X + 1, Y, LHPOWER);
    grid.getPlants().add(new CityLocation(X - 1, Y));
    decayed(TerrainKind.ROAD, VROADPOWER, LHPOWER);

    grid.distribute(100);

    assertThat(grid.isPowered(X + 1, Y)).isTrue();
  }
}
