package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.gameplay.building.StationTown.FIRST_STATION;
import static micropolisj.gameplay.building.StationTown.ZONE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.route.RoadlessZones;
import micropolisj.gameplay.route.TripCheck;
import micropolisj.gameplay.route.TripOutcome;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** What the query tool and the list of zones without a road tell about stations (#400). */
class StationQueryTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final RoadBuilder roads = new RoadBuilder(parts);
  private final StationTown town = new StationTown(parts, roads);

  StationQueryTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    // the networks alone; StationWalkTripsTest covers the walks
    parts.getSettings().switchRule(CityRule.WALK_TO_STATIONS, /* on= */ false);
    town.build();
  }

  private TripOutcome outcome() {
    return new TripCheck(parts.getMap(), parts.getSettings())
        .outcomeFor(ZoneType.RESIDENTIAL, ZONE, ZONE);
  }

  @Test
  void tripsArriveOverStations() {
    assertThat(outcome()).isEqualTo(TripOutcome.ARRIVED);
  }

  @Test
  void noTripArrivesOverARailWithoutStations() {
    town.roadInsteadOfStation(FIRST_STATION);

    assertThat(outcome()).isEqualTo(TripOutcome.NO_DESTINATION);
  }

  @Test
  void aZoneBesideRailsOnlyHasNoRoad() {
    roads.railColumn(ZONE, 24, 28);
    parts.getMap().setTile(ZONE, ZONE, RESCLR);
    parts.getMap().setTilePower(ZONE, ZONE, /* power= */ true);

    assertThat(new RoadlessZones(parts.getMap(), parts.getSettings()).find())
        .containsExactly(new CityLocation(ZONE, ZONE));
  }
}
