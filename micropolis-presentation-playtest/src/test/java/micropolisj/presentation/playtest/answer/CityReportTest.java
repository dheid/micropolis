package micropolisj.presentation.playtest.answer;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Random;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.City;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.gameplay.evaluation.EvaluationView;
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

  @Test
  void namesTheShareOfTheTripsThatArrived() {
    City city = new City(new Random(1));

    assertThat(
            CityReport.evaluation(
                    reported(city, new FakeCensus(city.getCensus(), OptionalInt.of(75))))
                .tripsArrivedPercent())
        .isEqualTo(75);
  }

  @Test
  void leavesOutTheShareOfTheTripsWhileThereWasNoTrip() {
    City city = new City(new Random(1));

    assertThat(CityReport.evaluation(reported(city)).tripsArrivedPercent()).isNull();
  }

  @Test
  void namesTheChangeOfTheShareOfAProblem() {
    City city = new City(new Random(1));
    EvaluationView evaluation = new FakeEvaluation(Map.of(CityProblem.CRIME, -9));

    assertThat(CityReport.evaluation(reported(city, city.getCensus(), evaluation)).problems())
        .containsExactly(new ProblemVotes("CRIME", 12, -9));
  }

  @Test
  void leavesOutTheChangeOfAProblemWithoutAnEarlierEvaluation() {
    City city = new City(new Random(1));
    EvaluationView evaluation = new FakeEvaluation(Map.of());

    assertThat(CityReport.evaluation(reported(city, city.getCensus(), evaluation)).problems())
        .containsExactly(new ProblemVotes("CRIME", 12, null));
  }

  private static ReportedCity reported(City city) {
    return reported(city, city.getCensus());
  }

  private static ReportedCity reported(City city, CensusView census) {
    return reported(city, census, city.getEvaluation());
  }

  private static ReportedCity reported(City city, CensusView census, EvaluationView evaluation) {
    return new ReportedCity(
        city.getSimulation()::time,
        city.getSettings()::getOptions,
        city.getBudget(),
        city.getBudgetNumbers(),
        city.getBudget()::getLoan,
        city.getPopulation(),
        city.getDemand(),
        city.getCensus().getPowerSupply(),
        evaluation,
        census,
        city.getCityMap(),
        Optional::empty);
  }
}
