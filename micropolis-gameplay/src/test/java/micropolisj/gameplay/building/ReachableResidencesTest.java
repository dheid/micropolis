package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.ZoneTown;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The homes of a city with {@link CityRule#REACHABLE_DESTINATIONS}. */
class ReachableResidencesTest {

  private static final int SCANS = 2_000;

  private final DeadEndTown town = new DeadEndTown(RESCLR);

  private void buildHouse() {
    town.getParts().getMap().setTile(ZoneTown.X - 1, ZoneTown.Y - 1, HOUSE);
  }

  private int houses() {
    return town.getParts().getZones().countHouses(ZoneTown.X, ZoneTown.Y);
  }

  private int mostHouses() {
    ResidentialZone zone = new ResidentialZone(town.getParts());
    int most = 0;
    for (int i = 0; i < SCANS; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
      most = Math.max(most, houses());
    }
    return most;
  }

  @Test
  void housesOnADeadEndDoNotGrow() {
    buildHouse();

    assertThat(mostHouses()).isEqualTo(1);
  }

  @Test
  void housesGrowWhenTheRoadLeadsToAShop() {
    town.leadTo(COMBASE);
    buildHouse();

    assertThat(mostHouses()).isGreaterThan(1);
  }

  @Test
  void housesBesideAStubDoNotGrow() {
    town.cutToStub();
    buildHouse();

    assertThat(mostHouses()).isEqualTo(1);
  }

  @Test
  void anEmptyZoneOnADeadEndBuildsItsFirstHouse() {
    assertThat(mostHouses()).isEqualTo(1);
  }

  @ParameterizedTest
  @EnumSource(
      value = CityRule.class,
      names = {"REACHABLE_DESTINATIONS", "CHEAPEST_ROUTES"})
  void withoutEitherRuleHousesOnADeadEndGrow(CityRule rule) {
    town.getParts().getSettings().switchRule(rule, /* on= */ false);
    buildHouse();

    assertThat(mostHouses()).isGreaterThan(1);
  }

  @Test
  void inTheClassicModeHousesOnADeadEndGrow() {
    town.getParts().getSettings().setMode(GameMode.CLASSIC);
    buildHouse();

    assertThat(mostHouses()).isGreaterThan(1);
  }
}
