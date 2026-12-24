package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.MessageRecorder;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.power.PowerTally;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AdvisorTest {

  private final MessageRecorder recorder = new MessageRecorder();
  private final Census census = new Census();
  private final CityBudget budget = new CityBudget();
  private final Demand demand = new Demand();
  private final CityEvents events = new CityEvents();
  private final Advisor advisor =
      new Advisor(
          new CityReadings(census, new PowerTally(), new History(), new CountGrid(0, 0)),
          demand,
          budget,
          events,
          rule -> false,
          () -> GameMode.MODERN);

  @BeforeEach
  void listen() {
    events.subscribe(recorder);
  }

  private void advise(int cityTime) {
    advisor.advise(new CityCondition(cityTime, 0, 0, 0, 0));
  }

  @Test
  void asksForPowerWhenZonesHaveNoPlant() {
    census.add(CensusCounter.RESIDENTIAL_ZONE, 11);
    advise(22);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.NEED_POWER);
  }

  @Test
  void complainsAboutHighTaxes() {
    budget.setCityTax(13);
    advise(64 + 51);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.HIGH_TAXES);
  }

  @Test
  void saysNothingInAWeekWithoutAdvice() {
    budget.setCityTax(13);
    advise(2);

    assertThat(recorder.getMessages()).isEmpty();
  }

  @Test
  void asksForAStadiumAndCapsTheDemand() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 501);
    advise(26);

    assertThat(demand.isResCap()).isTrue();
  }

  @Test
  void asksForASeaport() {
    census.add(CensusCounter.INDUSTRIAL_POPULATION, 71);
    advise(28);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.NEED_SEAPORT);
  }

  @Test
  void asksForAnAirport() {
    census.add(CensusCounter.COMMERCIAL_POPULATION, 101);
    advise(30);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.NEED_AIRPORT);
  }

  @Test
  void reportsBlackouts() {
    census.add(CensusCounter.UNPOWERED_ZONE, 4);
    census.add(CensusCounter.POWERED_ZONE, 6);
    advise(32);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.BLACKOUTS);
  }

  @Test
  void asksForPoliceInALargerTown() {
    advisor.advise(new CityCondition(48, 61, 0, 0, 0));

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.NEED_POLICE);
  }
}
