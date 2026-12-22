package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.TRAIN_STATION;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The stations that people walk to from a zone at 30/30. */
class StationStartsTest {

  private static final int ZONE = 30;

  private final CityParts parts = TownFixture.flatParts(1);
  private final TripStarts starts =
      new TripStarts(TripRoads.forCity(parts.getMap(), parts.getSettings()), parts.getSettings());

  StationStartsTest() {
    parts.getSettings().setMode(GameMode.MODERN);
  }

  private void stationCenter(int x, int y) {
    parts.getMap().setTile(x, y, TRAIN_STATION);
    parts.getMap().setTilePower(x, y, /* power= */ true);
  }

  @Test
  void aTripMayStartAtEveryStationInReach() {
    stationCenter(ZONE - 5, ZONE);
    stationCenter(ZONE + 8, ZONE);

    assertThat(starts.around(ZONE, ZONE).getCount()).isEqualTo(2);
  }

  @Test
  void aFartherStationIsALongerWalk() {
    stationCenter(ZONE + 8, ZONE);

    assertThat(starts.around(ZONE, ZONE).walkOf(0)).isEqualTo(6);
  }

  @Test
  void withoutTheRuleForAllRoadsATripStartsAtOneStation() {
    parts.getSettings().switchRule(CityRule.TRIPS_USE_ALL_ROADS, /* on= */ false);
    stationCenter(ZONE - 5, ZONE);
    stationCenter(ZONE + 8, ZONE);

    assertThat(starts.around(ZONE, ZONE).getCount()).isEqualTo(1);
  }

  /** Only a damaged city file holds centers of stations side by side. */
  @Test
  void survivesAMapFullOfStationCenters() {
    for (int y = ZONE - 8; y <= ZONE + 8; y++) {
      for (int x = ZONE - 8; x <= ZONE + 8; x++) {
        stationCenter(x, y);
      }
    }

    assertThat(starts.around(ZONE, ZONE).getCount()).isPositive();
  }
}
