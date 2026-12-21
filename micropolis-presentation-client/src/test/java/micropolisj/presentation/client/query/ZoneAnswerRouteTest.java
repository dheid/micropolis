package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** What the card of the query says of the route of the trips of a zone. */
class ZoneAnswerRouteTest {
  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static ZoneAnswer answer(List<CityLocation> route) {
    ZoneStatus zone = new ZoneStatus();
    zone.setBuilding(7);
    zone.setPopDensity(1);
    zone.setLandValue(5);
    zone.setCrimeLevel(9);
    zone.setPollution(13);
    zone.setGrowthRate(18);
    zone.setRoute(route);
    return ZoneAnswer.forZone(4, 5, zone, GameOptions.defaults());
  }

  private static List<CityLocation> cells(int count) {
    return IntStream.range(0, count).mapToObj(x -> new CityLocation(x, 2)).toList();
  }

  @Test
  void carriesThePositionsOfTheRoute() {
    assertThat(answer(cells(3)).route()).containsExactlyElementsOf(cells(3));
  }

  @Test
  void countsTheTilesOfTheRoute() {
    assertThat(answer(cells(8)).routeLength()).isEqualTo(8);
  }

  @Test
  void saysHowManyTilesTheTripsDrive() {
    assertThat(answer(cells(8)).spoken()).contains("Its trips drive 8 tiles.");
  }

  @Test
  void saysOneTileInTheSingular() {
    assertThat(answer(cells(1)).spoken()).contains("Its trips drive 1 tile.");
  }

  @Test
  void saysNothingOfTheTripsWithoutARoute() {
    assertThat(answer(List.of()).spoken()).doesNotContain("trips drive");
  }
}
