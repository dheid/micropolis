package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.function.Predicate;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.MessageRecorder;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.power.PowerTally;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

/** The advice "More roads required" in a city of zones that rails connect (#1257). */
class RailAdviceTest {

  private static final int NEED_ROADS_WEEK = 14;
  private static final int ZONES = 20;

  private final MessageRecorder recorder = new MessageRecorder();
  private final Census census = new Census();

  private void adviseWith(Set<CityRule> rules) {
    CityEvents events = new CityEvents();
    events.subscribe(recorder);
    Predicate<CityRule> active = rules::contains;
    Advisor advisor =
        new Advisor(
            new CityReadings(census, new PowerTally(), new History(), new CountGrid(0, 0)),
            new Demand(),
            new CityBudget(),
            events,
            active,
            () -> GameMode.MODERN);
    advisor.advise(new CityCondition(NEED_ROADS_WEEK, 0, 0, 0, 0));
  }

  @Test
  void asksForRoadsInACityOfRailsWhenTheRuleIsOff() {
    census.add(CensusCounter.RESIDENTIAL_ZONE, ZONES);
    census.add(CensusCounter.RAIL, ZONES * 2);
    adviseWith(Set.of());

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.NEED_ROADS);
  }

  @Test
  void countsRailsAsRoadsWhenTheRuleIsOn() {
    census.add(CensusCounter.RESIDENTIAL_ZONE, ZONES);
    census.add(CensusCounter.RAIL, ZONES * 2);
    adviseWith(Set.of(CityRule.RAILS_COUNT_AS_ROADS));

    assertThat(recorder.getMessages()).isEmpty();
  }

  @Test
  void stillAsksForRoadsInAThinlyConnectedCityWhenTheRuleIsOn() {
    census.add(CensusCounter.RESIDENTIAL_ZONE, ZONES);
    census.add(CensusCounter.ROAD, ZONES);
    census.add(CensusCounter.RAIL, ZONES / 2 - 1);
    adviseWith(Set.of(CityRule.RAILS_COUNT_AS_ROADS));

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.NEED_ROADS);
  }
}
