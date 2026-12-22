package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.statistics.History;
import micropolisj.gameplay.view.DemandBrake;
import org.junit.jupiter.api.Test;

/** The brakes that an update of the demand finds. */
class DemandBrakeTest {

  private static final int HIGHEST_TAX = 20;

  private final Census census = new Census();
  private final Demand demand = new Demand();

  @Test
  void namesABrakeForEachKindOfDemand() {
    census.add(CensusCounter.COMMERCIAL_POPULATION, 3);
    demand.restore(-500, -500, -500);
    demand.update(census, new History(), HIGHEST_TAX, 0, rule -> false);

    assertThat(new DemandBrake[] {demand.getResBrake(), demand.getComBrake(), demand.getIndBrake()})
        .containsExactly(DemandBrake.HIGH_TAXES, DemandBrake.HIGH_TAXES, DemandBrake.HIGH_TAXES);
  }

  @Test
  void namesTheMissingStadiumThatCapsTheDemand() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 501);
    demand.assessStadiumNeed(census, CensusCounter.STADIUM);
    demand.update(new Census(), new History(), 7, 0, rule -> false);

    assertThat(demand.getResBrake()).isEqualTo(DemandBrake.MISSING_STADIUM);
  }

  @Test
  void forgetsTheBrakesWithTheValvesOfACityFile() {
    demand.update(census, new History(), HIGHEST_TAX, 0, rule -> false);
    demand.restore(0, 0, 0);

    assertThat(new DemandBrake[] {demand.getResBrake(), demand.getComBrake(), demand.getIndBrake()})
        .containsOnly(DemandBrake.NONE);
  }
}
