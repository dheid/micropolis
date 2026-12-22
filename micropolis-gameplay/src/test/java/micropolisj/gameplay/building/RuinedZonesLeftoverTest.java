package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.CHURCH;
import static micropolisj.foundation.map.TileConstants.COMCLR;
import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.INDCLR;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.RZB;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.ZoneTown;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** The rule RUINED_ZONES_REGROW: what is left of a building whose center is gone. */
class RuinedZonesLeftoverTest {

  private static final int X = ZoneTown.X;
  private static final int Y = ZoneTown.Y;
  private static final int SCANS = 5_000;
  private static final int HIGH_DEMAND = 2_000;

  /** Ticks in which the grid is scanned again. */
  private static final int RESCAN_TICKS = 56;

  /** A powered town in which a monster has stomped only the center of the building. */
  private static CityParts stomped(char building) {
    CityParts parts = ZoneTown.with(31, building);
    RuinedTown.switchRegrowth(parts, /* on= */ true);
    TramplingMonster.step(parts, X, Y);
    TownFixture.tick(new City(parts), RESCAN_TICKS);
    // the explosion of a developed building lights its corners, which burn out
    RuinedTown.burnOut(parts.getMap(), X, Y);
    return parts;
  }

  /** An empty residential zone among the eight other tiles of the given building. */
  private static CityParts ruin(char building, boolean rule, ScriptedDraws draws) {
    CityParts parts = RuinedTown.with(draws, building, rule);
    parts.getMap().setTile(RuinedTown.X, RuinedTown.Y, RESCLR);
    return parts;
  }

  private static int housesBuilt(CityParts parts, int value) {
    new ResidentialLots(parts.getMap(), parts.getRandom(), parts.getSettings())
        .buildHouse(RuinedTown.X, RuinedTown.Y, value);
    return parts.getZones().countHouses(RuinedTown.X, RuinedTown.Y);
  }

  @Test
  void housesComeBackToAHighRiseWhoseCenterWasStomped() {
    CityParts parts = stomped(RZB);
    ResidentialZone zone = new ResidentialZone(parts);
    for (int i = 0; i < SCANS && parts.getZones().countHouses(X, Y) == 0; i++) {
      parts.getDemand().setResValve(HIGH_DEMAND);
      zone.processTile(X, Y);
    }

    assertThat(parts.getZones().countHouses(X, Y)).isPositive();
  }

  @ParameterizedTest
  @ValueSource(ints = {RZB, HOSPITAL, CHURCH})
  void takesTheLeftoverTilesOfALargeResidentialBuildingForFreeLots(int building) {
    assertThat(housesBuilt(ruin((char) building, /* rule= */ true, new ScriptedDraws()), 0))
        .isEqualTo(1);
  }

  @ParameterizedTest
  @ValueSource(ints = {RZB, HOSPITAL, CHURCH})
  void buildsNoHouseOnLeftoverTilesWithTheRuleOff(int building) {
    assertThat(housesBuilt(ruin((char) building, /* rule= */ false, new ScriptedDraws()), 0))
        .isZero();
  }

  @Test
  void drawsNothingForLeftoverTilesWithTheRuleOff() {
    ScriptedDraws draws = new ScriptedDraws();
    housesBuilt(ruin(RZB, /* rule= */ false, draws), 0);

    assertThat(draws.bounds()).isEqualTo(List.of());
  }

  @Test
  void leavesTheTilesOfAStandingBuilding() {
    CityParts parts = RuinedTown.with(new ScriptedDraws(), RZB, /* rule= */ true);
    ZoneTown.set(parts.getMap(), RuinedTown.X + 1, RuinedTown.Y, RZB);
    parts.getMap().setTile(RuinedTown.X, RuinedTown.Y, RESCLR);
    for (int y = RuinedTown.Y - 1; y <= RuinedTown.Y + 1; y++) {
      parts.getMap().setTile(RuinedTown.X - 1, y, HOUSE);
    }

    assertThat(housesBuilt(parts, 0)).isEqualTo(3);
  }

  @Test
  void buildsNotOverAnOccupiedHouseLot() {
    CityParts parts = ruin(RZB, /* rule= */ true, new ScriptedDraws());
    for (int y = RuinedTown.Y - 1; y <= RuinedTown.Y + 1; y++) {
      for (int x = RuinedTown.X - 1; x <= RuinedTown.X + 1; x++) {
        if (x != RuinedTown.X || y != RuinedTown.Y) {
          parts.getMap().setTile(x, y, HOUSE);
        }
      }
    }
    housesBuilt(parts, 2);

    assertThat(TownFixture.countTiles(parts.getMap().getTiles(), HOUSE, HOUSE)).isEqualTo(8);
  }

  @ParameterizedTest
  @CsvSource({(int) CZB + ", " + (int) COMCLR, (int) IZB + ", " + (int) INDCLR})
  void aShopOrFactoryGrowsOverItsLeftoverTiles(int building, int empty) {
    CityParts parts = stomped((char) building);
    BuildingBehavior zone = empty == COMCLR ? new CommercialZone(parts) : new IndustrialZone(parts);
    for (int i = 0; i < SCANS && parts.getMap().getTile(X, Y) <= empty; i++) {
      parts.getDemand().setComValve(HIGH_DEMAND);
      parts.getDemand().setIndValve(HIGH_DEMAND);
      zone.processTile(X, Y);
    }

    assertThat((int) parts.getMap().getTile(X, Y)).isGreaterThan(empty);
  }
}
