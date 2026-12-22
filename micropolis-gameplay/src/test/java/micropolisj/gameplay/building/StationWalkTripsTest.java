package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/**
 * The trips of a zone at 30/30 without a road: people walk six tiles to a station, ride north and
 * walk six tiles from the second station to a shop.
 */
class StationWalkTripsTest {

  private static final int COLUMN = 30;
  private static final int ZONE_Y = 30;
  private static final int FIRST_STATION = 22;
  private static final int SECOND_STATION = 9;
  private static final int SHOP_Y = 2;

  private final CityParts parts = TownFixture.flatParts(1);
  private final RoadBuilder roads = new RoadBuilder(parts);
  private final StationTown town = new StationTown(parts, roads);

  StationWalkTripsTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    town.station(COLUMN, FIRST_STATION);
    roads.railColumn(COLUMN, SECOND_STATION + 2, FIRST_STATION - 2);
    town.station(COLUMN, SECOND_STATION);
    parts.getMap().setTile(COLUMN, SHOP_Y, COMBASE);
  }

  private int tripsFrom(int zoneY) {
    return new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, COLUMN, zoneY);
  }

  @Test
  void peopleWalkSixTilesToAndFromTheTrain() {
    assertThat(tripsFrom(ZONE_Y)).isEqualTo(1);
  }

  @Test
  void aStationSevenTilesAwayIsTooFar() {
    assertThat(tripsFrom(ZONE_Y + 1)).isEqualTo(-1);
  }

  @Test
  void aShopSevenTilesFromTheStationIsTooFar() {
    parts.getMap().setTile(COLUMN, SHOP_Y, (char) 0);
    parts.getMap().setTile(COLUMN, SHOP_Y - 1, COMBASE);

    assertThat(tripsFrom(ZONE_Y)).isZero();
  }

  @Test
  void nobodyWalksToAStationWithoutPower() {
    parts.getMap().setTilePower(COLUMN, FIRST_STATION, /* power= */ false);

    assertThat(tripsFrom(ZONE_Y)).isEqualTo(-1);
  }

  @Test
  void nobodyWalksFromAStationWithoutPower() {
    parts.getMap().setTilePower(COLUMN, SECOND_STATION, /* power= */ false);

    assertThat(tripsFrom(ZONE_Y)).isZero();
  }

  @Test
  void aStationIsNoWayToAShopWithoutARide() {
    parts.getMap().setTile(COLUMN + 7, FIRST_STATION, COMBASE);
    parts.getMap().setTile(COLUMN, SHOP_Y, (char) 0);

    assertThat(tripsFrom(ZONE_Y)).isZero();
  }

  @Test
  void nobodyWalksWithTheRuleOff() {
    parts.getSettings().switchRule(CityRule.WALK_TO_STATIONS, /* on= */ false);

    assertThat(tripsFrom(ZONE_Y)).isEqualTo(-1);
  }

  @Test
  void nobodyWalksWithoutTheStationRule() {
    parts.getSettings().switchRule(CityRule.TRAIN_STATIONS, /* on= */ false);

    assertThat(tripsFrom(ZONE_Y)).isEqualTo(-1);
  }

  @Test
  void aRideCountsAsAVisitAtTheStation() {
    tripsFrom(ZONE_Y);

    assertThat(parts.getScans().getVisits().valueAt(COLUMN, SECOND_STATION)).isPositive();
  }
}
