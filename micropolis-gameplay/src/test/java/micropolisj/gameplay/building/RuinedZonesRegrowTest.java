package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.INDCLR;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.ZoneTown;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The rule RUINED_ZONES_REGROW: a ruined zone grows again. */
class RuinedZonesRegrowTest {

  private static final int X = ZoneTown.X;
  private static final int Y = ZoneTown.Y;
  private static final int SCANS = 5_000;
  private static final int HIGH_DEMAND = 2_000;

  /** Ticks in which the grid is scanned again. */
  private static final int RESCAN_TICKS = 56;

  private static void rubbleAround(CityMap map, int x, int y) {
    for (int dy = -1; dy <= 1; dy++) {
      for (int dx = -1; dx <= 1; dx++) {
        if (dx != 0 || dy != 0) {
          map.setTile(x + dx, y + dy, RUBBLE);
        }
      }
    }
  }

  /**
   * An empty residential zone among rubble, save for a power line on its southern lot, as rubble
   * conducts no power.
   */
  private static int housesOnRubble(boolean rule) {
    CityParts parts = ZoneTown.with(5, RESCLR);
    RuinedTown.switchRegrowth(parts, rule);
    rubbleAround(parts.getMap(), X, Y);
    parts.getMap().setTile(X, Y + 1, LHPOWER);
    TownFixture.tick(new City(parts), RESCAN_TICKS);
    ResidentialZone zone = new ResidentialZone(parts);
    for (int i = 0; i < SCANS; i++) {
      parts.getDemand().setResValve(HIGH_DEMAND);
      zone.processTile(X, Y);
    }
    return parts.getZones().countHouses(X, Y);
  }

  /** Lets fire reach the center from the north and then burn out into rubble. */
  private static void burnDown(CityParts parts) {
    FireSpread fire = new FireSpread(parts);
    for (int i = 0; i < SCANS && parts.getMap().getTile(X, Y) == IZB; i++) {
      parts.getMap().setTile(X, Y - 1, FIRE);
      fire.burn(X, Y - 1);
    }
    RuinedTown.burnOut(parts.getMap(), X, Y);
  }

  private static boolean factoryAfterAFire(boolean rule) {
    CityParts parts = ZoneTown.with(31, IZB);
    RuinedTown.switchRegrowth(parts, rule);
    burnDown(parts);
    TownFixture.tick(new City(parts), RESCAN_TICKS);
    IndustrialZone zone = new IndustrialZone(parts);
    for (int i = 0; i < SCANS && parts.getMap().getTile(X, Y) <= INDCLR; i++) {
      parts.getDemand().setIndValve(HIGH_DEMAND);
      zone.processTile(X, Y);
    }
    return parts.getMap().getTile(X, Y) > INDCLR;
  }

  @ParameterizedTest
  @CsvSource({"true, true", "false, false"})
  void buildsHousesOnRubbleOnlyWithTheRule(boolean rule, boolean built) {
    assertThat(housesOnRubble(rule) > 0).isEqualTo(built);
  }

  @ParameterizedTest
  @CsvSource({"true, true", "false, false"})
  void rebuildsABurntDownFactoryOnlyWithTheRule(boolean rule, boolean rebuilt) {
    assertThat(factoryAfterAFire(rule)).isEqualTo(rebuilt);
  }
}
