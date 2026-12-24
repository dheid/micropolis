package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.MessageRecorder;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.power.PowerTally;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

/** The warning that crime or pollution is rising, before citizens leave (#1290). */
class TrendAdviceTest {

  private static final int HIGH_POLLUTION_WEEK = 35;
  private static final int POLLUTION_RISING_WEEK = 36;
  private static final int HIGH_CRIME_WEEK = 42;
  private static final int CRIME_RISING_WEEK = 43;

  private final MessageRecorder recorder = new MessageRecorder();
  private final History history = new History();

  private void advise(GameMode mode, int week, int pollution, int crime) {
    CityEvents events = new CityEvents();
    events.subscribe(recorder);
    Advisor advisor =
        new Advisor(
            new CityReadings(new Census(), new PowerTally(), history, new CountGrid(0, 0)),
            new Demand(),
            new CityBudget(),
            events,
            rule -> false,
            () -> mode);
    advisor.advise(new CityCondition(week, 0, pollution, crime, 0));
  }

  private static void record(int[] series, int yearAgo, int now) {
    series[12] = yearAgo;
    series[0] = now;
  }

  @Test
  void warnsAboutRisingCrime() {
    record(history.getCrime(), 40, 55);
    advise(GameMode.MODERN, CRIME_RISING_WEEK, 0, 55);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.CRIME_RISING);
  }

  @Test
  void leavesHighCrimeToTheHardWarning() {
    record(history.getCrime(), 60, 101);
    advise(GameMode.MODERN, HIGH_CRIME_WEEK, 0, 101);
    advise(GameMode.MODERN, CRIME_RISING_WEEK, 0, 101);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.HIGH_CRIME);
  }

  @Test
  void saysNothingAboutCrimeInTheClassicMode() {
    record(history.getCrime(), 40, 55);
    advise(GameMode.CLASSIC, CRIME_RISING_WEEK, 0, 55);

    assertThat(recorder.getMessages()).isEmpty();
  }

  @Test
  void warnsAboutRisingPollution() {
    record(history.getPollution(), 24, 33);
    advise(GameMode.MODERN, POLLUTION_RISING_WEEK, 33, 0);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.POLLUTION_RISING);
  }

  @Test
  void leavesHighPollutionToTheHardWarning() {
    record(history.getPollution(), 30, 61);
    advise(GameMode.MODERN, HIGH_POLLUTION_WEEK, 61, 0);
    advise(GameMode.MODERN, POLLUTION_RISING_WEEK, 61, 0);

    assertThat(recorder.getMessages()).containsExactly(MicropolisMessage.HIGH_POLLUTION);
  }

  @Test
  void saysNothingAboutPollutionInTheClassicMode() {
    record(history.getPollution(), 24, 33);
    advise(GameMode.CLASSIC, POLLUTION_RISING_WEEK, 33, 0);

    assertThat(recorder.getMessages()).isEmpty();
  }
}
