package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.MessageRecorder;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.power.PowerTally;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

/** The advisor knows the wind plant as a supply of power (#398). */
class AdvisorWindPlantTest {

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

  @Test
  void countsAWindPlantAsASupplyOfPower() {
    events.subscribe(recorder);
    census.add(CensusCounter.RESIDENTIAL_ZONE, 11);
    census.add(CensusCounter.WIND_PLANT, 1);

    advisor.advise(new CityCondition(22, 0, 0, 0, 0));

    assertThat(recorder.getMessages()).isEmpty();
  }
}
