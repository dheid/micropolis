package micropolisj.gameplay.census;

import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.MessageRecorder;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.power.PowerTally;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;

/** A city whose population the advisor counts week after week, for tests of what it says. */
final class ShrinkingCity {
  private final MessageRecorder recorder = new MessageRecorder();

  @Getter(AccessLevel.PACKAGE)
  private final Census census = new Census();

  @Getter(AccessLevel.PACKAGE)
  private final CityBudget budget = new CityBudget();

  private final Advisor advisor;

  ShrinkingCity() {
    CityEvents events = new CityEvents();
    events.subscribe(recorder);
    advisor =
        new Advisor(
            new CityReadings(census, new PowerTally(), new History(), new CountGrid(0, 0)),
            new Demand(),
            budget,
            events,
            rule -> false,
            () -> GameMode.MODERN);
  }

  List<MicropolisMessage> getMessages() {
    return recorder.getMessages();
  }

  /** Counts the residents and the commercial population of the next scan. */
  void populate(int residents, int commercial) {
    census.clear();
    census.add(CensusCounter.RESIDENTIAL_POPULATION, residents);
    census.add(CensusCounter.COMMERCIAL_POPULATION, commercial);
  }

  /** Lets the advisor look at the city in the week, without a problem it could name. */
  void advise(int cityTime) {
    advise(new CityCondition(cityTime, 0, 0, 0, 0));
  }

  void advise(CityCondition condition) {
    advisor.advise(condition);
  }
}
