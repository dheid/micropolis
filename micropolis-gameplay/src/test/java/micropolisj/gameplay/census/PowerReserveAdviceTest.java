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
import org.junit.jupiter.api.Test;

/** The warning that the power plants are nearly at their limit (#1287). */
class PowerReserveAdviceTest {

  private static final int BLACKOUT_WEEK = 32;
  private static final int RESERVE_WEEK = 33;
  private static final int CAPACITY = 1000;

  private final MessageRecorder recorder = new MessageRecorder();
  private final Census census = new Census();
  private final PowerTally power = new PowerTally();

  private void advise(GameMode mode, int week) {
    CityEvents events = new CityEvents();
    events.subscribe(recorder);
    Advisor advisor =
        new Advisor(
            new CityReadings(census, power, new History(), new CountGrid(0, 0)),
            new Demand(),
            new CityBudget(),
            events,
            rule -> false,
            () -> mode);
    advisor.advise(new CityCondition(week, 0, 0, 0, 0));
  }

  @Test
  void warnsWhenNinetyPercentOfTheCapacityIsInUse() {
    power.add(CAPACITY, 100);
    advise(GameMode.MODERN, RESERVE_WEEK);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.POWER_RESERVE_LOW);
  }

  @Test
  void saysNothingAtEightyNinePointNinePercent() {
    power.add(CAPACITY, 101);
    advise(GameMode.MODERN, RESERVE_WEEK);

    assertThat(recorder.getMessages()).isEmpty();
  }

  @Test
  void warnsAboutAGridThatIsNotQuiteFull() {
    power.add(CAPACITY, 1);
    advise(GameMode.MODERN, RESERVE_WEEK);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.POWER_RESERVE_LOW);
  }

  @Test
  void saysNothingInTheClassicMode() {
    power.add(CAPACITY, 50);
    advise(GameMode.CLASSIC, RESERVE_WEEK);

    assertThat(recorder.getMessages()).isEmpty();
  }

  @Test
  void leavesABlackoutToTheAdviceAboutIt() {
    census.add(CensusCounter.UNPOWERED_ZONE, 4);
    census.add(CensusCounter.POWERED_ZONE, 6);
    power.add(CAPACITY, 50);
    advise(GameMode.MODERN, BLACKOUT_WEEK);
    advise(GameMode.MODERN, RESERVE_WEEK);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.BLACKOUTS);
  }

  @Test
  void leavesABrownoutToItsReport() {
    power.add(CAPACITY, -1);
    advise(GameMode.MODERN, RESERVE_WEEK);

    assertThat(recorder.getMessages()).isEmpty();
  }

  @Test
  void warnsWhenOneOfTwoSeparateGridsIsNearlyFull() {
    power.add(100, 5);
    power.add(900, 450);
    advise(GameMode.MODERN, RESERVE_WEEK);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.POWER_RESERVE_LOW);
  }
}
