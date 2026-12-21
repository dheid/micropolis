package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class DemandTest {

  private final Census census = new Census();
  private final Demand demand = new Demand();

  @Test
  void countsEightResidentsAsOnePersonOfTheTotalPopulation() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 80);
    census.add(CensusCounter.COMMERCIAL_POPULATION, 3);
    census.add(CensusCounter.INDUSTRIAL_POPULATION, 4);

    assertThat(Demand.countPopulation(census)).isEqualTo(17);
  }

  @Test
  void anEmptyCityAttractsResidentsAndIndustry() {
    demand.update(census, new History(), 7, 0, PortTrade.NONE);

    assertThat(new int[] {demand.getResValve(), demand.getComValve(), demand.getIndValve()})
        .containsExactly(180, -600, 600);
  }

  @Test
  void fewerThanEightResidentsAttractNewOnesLikeAnEmptyCity() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 4);
    demand.update(census, new History(), 7, 0, PortTrade.NONE);

    assertThat(demand.getResValve()).isEqualTo(180);
  }

  @Test
  void dropsTheFractionOfTheNewValveLikeTheOriginal() {
    census.add(CensusCounter.COMMERCIAL_POPULATION, 3);
    demand.restore(0, 1000, 0);
    demand.update(census, new History(), 7, 0, PortTrade.NONE);

    assertThat(demand.getComValve()).isEqualTo(562);
  }

  @Test
  void valvesStopAtTheirLimit() {
    demand.restore(5000, -5000, 5000);

    assertThat(new int[] {demand.getResValve(), demand.getComValve(), demand.getIndValve()})
        .containsExactly(2000, -1500, 1500);
  }

  @Test
  void aMissingStadiumCapsResidentialDemand() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 501);
    demand.assessStadiumNeed(census, CensusCounter.STADIUM);
    demand.update(new Census(), new History(), 7, 0, PortTrade.NONE);

    assertThat(demand.getResValve()).isZero();
  }

  @Test
  void aMissingSeaportCapsIndustrialDemand() {
    census.add(CensusCounter.INDUSTRIAL_POPULATION, 71);
    demand.assessSeaportNeed(census, CensusCounter.SEAPORT);
    demand.update(new Census(), new History(), 7, 0, PortTrade.NONE);

    assertThat(demand.getIndValve()).isZero();
  }

  @Test
  void anAirportLiftsTheCommercialCap() {
    census.add(CensusCounter.COMMERCIAL_POPULATION, 101);
    census.count(CensusCounter.AIRPORT);
    demand.assessAirportNeed(census, CensusCounter.AIRPORT);

    assertThat(demand.isComCap()).isFalse();
  }

  @Test
  void restoringDropsTheCaps() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 501);
    demand.assessStadiumNeed(census, CensusCounter.STADIUM);
    demand.restore(0, 0, 0);

    assertThat(demand.isResCap()).isFalse();
  }
}
