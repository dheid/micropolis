package micropolisj.presentation.playtest.answer;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class CityReportTest {

  @Test
  void digestsTheTilesWithTheirPowerBit() {
    City city = new City(new Random(1));
    city.getCityMap().setTile(3, 4, RIVER);
    city.getCityMap().setTilePower(5, 6, /* power= */ true);
    city.getCityMap().setTile(7, 8, DIRT);

    assertThat(CityReport.status(reported(city)).mapDigest())
        .isEqualTo(
            String.format(Locale.ROOT, "%08x", Arrays.deepHashCode(city.getCityMap().getTiles())));
  }

  private static ReportedCity reported(City city) {
    return new ReportedCity(
        city.getSimulation()::time,
        city.getSettings()::getOptions,
        city.getBudget(),
        city.getBudgetNumbers(),
        city.getBudget()::getLoan,
        city.getPopulation(),
        city.getDemand(),
        city.getEvaluation(),
        city.getCensus(),
        city.getCityMap(),
        Optional::empty);
  }
}
