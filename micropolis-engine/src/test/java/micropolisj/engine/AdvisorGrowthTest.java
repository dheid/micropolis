package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.census.Advisor;
import micropolisj.engine.census.Census;
import micropolisj.engine.census.Demand;
import micropolisj.engine.economy.CityBudget;
import micropolisj.engine.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

class AdvisorGrowthTest {

  private final MessageRecorder recorder = new MessageRecorder();
  private final Census census = new Census();
  private final CityEvents events = new CityEvents();
  private final Advisor advisor = new Advisor(census, new Demand(), new CityBudget(), events);

  private void advise(int cityTime) {
    advisor.advise(new CityCondition(cityTime, 0, 0, 0, 0));
  }

  @Test
  void celebratesAReachedPopulation() {
    events.addListener(recorder);
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 50);
    advise(4);
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 50);
    advise(8);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.POP_2K_REACHED);
  }

  @Test
  void doesNotRepeatAMilestoneAfterThePopulationRecovers() {
    events.addListener(recorder);
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 50);
    advise(4);
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 50);
    advise(8);
    census.restore(CensusCounter.RESIDENTIAL_POPULATION, 50);
    advise(12);
    census.restore(CensusCounter.RESIDENTIAL_POPULATION, 100);
    advise(16);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.POP_2K_REACHED);
  }

  @Test
  void remembersTheCityPopulation() {
    census.add(CensusCounter.COMMERCIAL_POPULATION, 2);
    advise(4);

    assertThat(advisor.getCityPopulation()).isEqualTo(320);
  }
}
