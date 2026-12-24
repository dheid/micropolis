package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.census.Advisor;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.census.CityReadings;
import micropolisj.gameplay.census.CountGrid;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.power.PowerTally;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class AdvisorGrowthTest {

  private final MessageRecorder recorder = new MessageRecorder();
  private final Census census = new Census();
  private final CityEvents events = new CityEvents();
  private final Advisor advisor =
      new Advisor(
          new CityReadings(census, new PowerTally(), new History(), new CountGrid(0, 0)),
          new Demand(),
          new CityBudget(),
          events,
          rule -> false,
          () -> GameMode.MODERN);

  private void advise(int cityTime) {
    advisor.advise(new CityCondition(cityTime, 0, 0, 0, 0));
  }

  @Test
  void celebratesAReachedPopulation() {
    events.subscribe(recorder);
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 50);
    advise(4);
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 50);
    advise(8);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.POP_2K_REACHED);
  }

  @Test
  void doesNotRepeatAMilestoneAfterThePopulationRecovers() {
    events.subscribe(recorder);
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 50);
    advise(4);
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 50);
    advise(8);
    census.restore(CensusCounter.RESIDENTIAL_POPULATION, 50);
    advise(12);
    census.restore(CensusCounter.RESIDENTIAL_POPULATION, 100);
    advise(16);

    // the fall to 1,000 is explained as a drop, which this test does not look at
    assertThat(recorder.getMessages())
        .filteredOn(MicropolisMessage.POP_2K_REACHED::equals)
        .containsExactly(MicropolisMessage.POP_2K_REACHED);
  }

  @Test
  void remembersTheCityPopulation() {
    census.add(CensusCounter.COMMERCIAL_POPULATION, 2);
    advise(4);

    assertThat(advisor.getCityPopulation()).isEqualTo(320);
  }
}
