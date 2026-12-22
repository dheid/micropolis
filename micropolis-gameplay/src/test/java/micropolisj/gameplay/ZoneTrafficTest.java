package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** What the query tool finds of the traffic on a road. */
class ZoneTrafficTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  @BeforeEach
  void modernCity() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private int trafficOf(int tile, int trips) {
    parts.getMap().setTile(X, Y, (char) tile);
    for (int i = 0; i < trips; i++) {
      parts.getScans().getTraffic().addTrip(X, Y, parts.getRandom());
    }
    return city.getZoneQuery().statusAt(X, Y).getTraffic();
  }

  @ParameterizedTest
  @CsvSource({"0, 1", "1, 1", "2, 2", "3, 2", "4, 3", "5, 4"})
  void ratesTheTrafficOfARoad(int trips, int level) {
    assertThat(trafficOf(TileConstants.ROADS, trips)).isEqualTo(level);
  }

  @Test
  void ratesNoTrafficOfAHome() {
    assertThat(trafficOf(TileConstants.RESCLR, 5)).isZero();
  }

  @Test
  void ratesNoTrafficOfARail() {
    assertThat(trafficOf(TileConstants.RAILHPOWERV, 5)).isZero();
  }

  @Test
  void ratesNoTrafficInTheClassicMode() {
    city.getSettings().setMode(GameMode.CLASSIC);

    assertThat(trafficOf(TileConstants.ROADS, 5)).isZero();
  }
}
