package micropolisj.playtest.answer;

import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;
import micropolisj.engine.Micropolis;
import org.junit.jupiter.api.Test;

class CityReportTest {

  @Test
  void digestsTheTilesWithTheirPowerBit() {
    Micropolis city = new Micropolis(new Random(1));
    city.getCityMap().setTile(3, 4, RIVER);
    city.getCityMap().setTilePower(5, 6, /* power= */ true);
    city.getCityMap().setTile(7, 8, DIRT);

    assertThat(CityReport.status(reported(city)).mapDigest())
        .isEqualTo(
            String.format(Locale.ROOT, "%08x", Arrays.deepHashCode(city.getCityMap().getTiles())));
  }

  private static ReportedCity reported(Micropolis city) {
    return new ReportedCity(
        city.getSimulation()::time,
        city.getSettings()::getOptions,
        city.getBudget(),
        city::generateBudget,
        city::getCityPopulation,
        city.getDemand(),
        city.getEvaluation(),
        city.getCensus(),
        city.getCityMap());
  }
}
