package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.economy.CityBudget;
import org.junit.jupiter.api.Test;

/** What costs a city without problems and with a constant population the most points. */
class GreatestLossTest {
  private final Census census = new Census();
  private final Demand demand = new Demand();
  private final CityBudget budget = new CityBudget();

  private ScoreLoss greatestLoss() {
    CityReadings city =
        new CityReadings(
            census, new FlatAverages(), demand, budget, () -> 0, () -> 0, rule -> false);
    return ScoreAssessment.assess(city, new ProblemSurvey(), 500, 0).greatestLoss();
  }

  private void cutPowerOfHalfTheZones() {
    census.restore(CensusCounter.POWERED_ZONE, 10);
    census.restore(CensusCounter.UNPOWERED_ZONE, 10);
  }

  @Test
  void aWellRunCityHasNone() {
    assertThat(greatestLoss()).isEqualTo(ScoreLoss.NONE);
  }

  @Test
  void namesAMissingStadium() {
    demand.setResCap(true);

    assertThat(greatestLoss()).isEqualTo(ScoreLoss.MISSING_STADIUM);
  }

  @Test
  void namesZonesWithoutPower() {
    cutPowerOfHalfTheZones();

    assertThat(greatestLoss()).isEqualTo(ScoreLoss.UNPOWERED_ZONES);
  }

  @Test
  void unpoweredZonesOutweighAMissingStadium() {
    demand.setResCap(true);
    cutPowerOfHalfTheZones();

    assertThat(greatestLoss()).isEqualTo(ScoreLoss.UNPOWERED_ZONES);
  }

  @Test
  void aMissingStadiumOutweighsAMissingAirport() {
    demand.setResCap(true);
    demand.setComCap(true);

    assertThat(greatestLoss()).isEqualTo(ScoreLoss.MISSING_STADIUM);
  }

  @Test
  void aSmallLossIsNotWorthTelling() {
    budget.setCityTax(9);

    assertThat(greatestLoss()).isEqualTo(ScoreLoss.NONE);
  }
}
