package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.HRAILROAD;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.gameplay.building.StationTown.END_Y;
import static micropolisj.gameplay.building.StationTown.FIRST_STATION;
import static micropolisj.gameplay.building.StationTown.RAIL_Y;
import static micropolisj.gameplay.building.StationTown.SECOND_STATION;
import static micropolisj.gameplay.building.StationTown.ZONE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** Trips use rails only between stations, with {@link CityRule#TRAIN_STATIONS} (#400). */
class StationTripsTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final RoadBuilder roads = new RoadBuilder(parts);
  private final StationTown town = new StationTown(parts, roads);

  StationTripsTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    // the networks alone; StationWalkTripsTest covers the walks
    parts.getSettings().switchRule(CityRule.WALK_TO_STATIONS, /* on= */ false);
    town.build();
  }

  @Test
  void aTripRidesFromStationToStation() {
    assertThat(town.makeTraffic()).isEqualTo(1);
  }

  @Test
  void withoutStationsTheRailCarriesNoTrip() {
    town.roadInsteadOfStation(FIRST_STATION);
    town.roadInsteadOfStation(SECOND_STATION);

    assertThat(town.makeTraffic()).isZero();
  }

  @Test
  void withOneStationTheRailCarriesNoTrip() {
    town.roadInsteadOfStation(SECOND_STATION);

    assertThat(town.makeTraffic()).isZero();
  }

  @Test
  void aStationWithoutPowerIsNoWay() {
    parts.getMap().setTilePower(ZONE, FIRST_STATION, /* power= */ false);

    assertThat(town.makeTraffic()).isZero();
  }

  @Test
  void aStationTileTakesNoDensity() {
    town.makeTraffic();

    assertThat(parts.getScans().getTrafficDensity(ZONE, FIRST_STATION)).isZero();
  }

  /** The road ends at a level crossing, the line goes on to the east. */
  @Test
  void aTripDoesNotChangeFromRoadToRailAtALevelCrossing() {
    town.roadInsteadOfStation(FIRST_STATION);
    parts.getMap().setTile(ZONE, RAIL_Y, HRAILROAD);
    roads.column(ZONE, RAIL_Y + 1, 21);
    for (int y = 10; y < RAIL_Y; y++) {
      parts.getMap().setTile(ZONE, y, (char) 0);
    }
    for (int x = ZONE + 1; x < 40; x++) {
      parts.getMap().setTile(x, RAIL_Y, LHRAIL);
    }
    town.station(41, RAIL_Y);
    parts.getMap().setTile(43, RAIL_Y, COMBASE);

    assertThat(town.makeTraffic()).isZero();
  }

  @Test
  void aTrainRidesThroughALevelCrossing() {
    parts.getMap().setTile(ZONE, RAIL_Y, HRAILROAD);

    assertThat(town.makeTraffic()).isEqualTo(1);
  }

  @Test
  void aDestinationBesideARailIsNotReached() {
    parts.getMap().setTile(ZONE, END_Y, (char) 0);
    parts.getMap().setTile(ZONE + 1, RAIL_Y, COMBASE);

    assertThat(town.makeTraffic()).isZero();
  }

  @Test
  void aZoneThatOnlyTouchesRailsStartsNoTrip() {
    roads.railColumn(ZONE, 24, 28);

    assertThat(town.makeTraffic()).isEqualTo(-1);
  }

  @Test
  void theRandomWalkStillChangesFromRoadToRailAnywhere() {
    parts.getSettings().switchRule(CityRule.CHEAPEST_ROUTES, /* on= */ false);
    roads.railColumn(ZONE, 24, 28);

    assertThat(town.makeTraffic()).isNotNegative();
  }
}
