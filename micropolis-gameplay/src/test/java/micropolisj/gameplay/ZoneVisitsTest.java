package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** What the query tool finds of the trips that arrive at a shop or a factory. */
class ZoneVisitsTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  @BeforeEach
  void modernCity() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private int visitsOf(int tile, int trips) {
    parts.getMap().setTile(X, Y, (char) tile);
    for (int i = 0; i < trips; i++) {
      parts.getScans().getVisits().addVisit(X, Y + 2);
    }
    return city.getZoneQuery().statusAt(X, Y).getVisits();
  }

  @ParameterizedTest
  @CsvSource({"0, 1", "1, 2", "3, 2", "4, 3", "9, 3", "10, 4"})
  void ratesTheVisitsOfAShop(int trips, int level) {
    assertThat(visitsOf(TileConstants.COMCLR, trips)).isEqualTo(level);
  }

  @Test
  void ratesTheVisitsOfAFactory() {
    assertThat(visitsOf(TileConstants.INDCLR, 4)).isEqualTo(3);
  }

  @Test
  void countsTheVisitsOfTheWholeZoneForEveryTileOfIt() {
    parts.getMap().setTile(X - 1, Y - 1, (char) (TileConstants.COMCLR - 4));

    assertThat(visitsOf(TileConstants.COMCLR, 4))
        .isEqualTo(city.getZoneQuery().statusAt(X - 1, Y - 1).getVisits());
  }

  @Test
  void ratesNoVisitsOfAHome() {
    assertThat(visitsOf(TileConstants.RESCLR, 4)).isZero();
  }

  @Test
  void ratesNoVisitsWhileTheyDoNotDriveGrowth() {
    city.getSettings().switchRule(CityRule.VISITS_DRIVE_GROWTH, /* on= */ false);

    assertThat(visitsOf(TileConstants.COMCLR, 4)).isZero();
  }

  @Test
  void ratesNoVisitsWithoutTheRoutesThatCountThem() {
    city.getSettings().switchRule(CityRule.CHEAPEST_ROUTES, /* on= */ false);

    assertThat(visitsOf(TileConstants.COMCLR, 4)).isZero();
  }
}
