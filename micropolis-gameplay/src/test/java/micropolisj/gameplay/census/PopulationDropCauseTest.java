package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PopulationDropCauseTest {

  private static final int CHECK_WEEK = 8;

  private final ShrinkingCity city = new ShrinkingCity();

  @BeforeEach
  void startWithAHealthyTown() {
    city.populate(100, 10);
    city.advise(4);
    city.populate(40, 10);
  }

  @Test
  void blamesBlackouts() {
    city.getCensus().add(CensusCounter.UNPOWERED_ZONE, 4);
    city.getCensus().add(CensusCounter.POWERED_ZONE, 6);
    city.advise(CHECK_WEEK);

    assertThat(city.getMessages()).containsExactly(MicropolisMessage.POPULATION_DROP_BLACKOUT);
  }

  @Test
  void blamesTooFewJobs() {
    city.populate(100, 4);
    city.advise(CHECK_WEEK);

    assertThat(city.getMessages()).containsExactly(MicropolisMessage.POPULATION_DROP_JOBS);
  }

  @Test
  void blamesPollution() {
    city.advise(new CityCondition(CHECK_WEEK, 0, 61, 0, 0));

    assertThat(city.getMessages()).containsExactly(MicropolisMessage.POPULATION_DROP_POLLUTION);
  }

  @Test
  void blamesCrime() {
    city.advise(new CityCondition(CHECK_WEEK, 0, 0, 101, 0));

    assertThat(city.getMessages()).containsExactly(MicropolisMessage.POPULATION_DROP_CRIME);
  }

  @Test
  void blamesTraffic() {
    city.advise(new CityCondition(CHECK_WEEK, 0, 0, 0, 61));

    assertThat(city.getMessages()).containsExactly(MicropolisMessage.POPULATION_DROP_TRAFFIC);
  }

  @Test
  void blamesTaxes() {
    city.getBudget().setCityTax(13);
    city.advise(CHECK_WEEK);

    assertThat(city.getMessages()).containsExactly(MicropolisMessage.POPULATION_DROP_TAXES);
  }

  @Test
  void namesTheProblemThatHurtsMostFirst() {
    city.getCensus().add(CensusCounter.UNPOWERED_ZONE, 10);
    city.advise(new CityCondition(CHECK_WEEK, 0, 61, 101, 61));

    assertThat(city.getMessages()).containsExactly(MicropolisMessage.POPULATION_DROP_BLACKOUT);
  }
}
