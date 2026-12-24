package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityCondition;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.MessageRecorder;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.power.PowerTally;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

/** The advisor names once a year the district whose land value keeps falling (#1337). */
class DeclineAdviceTest {

  private static final int WEEKS_PER_YEAR = 48;

  private final CountGrid years = new CountGrid(20, 15);
  private final MessageRecorder messages = new MessageRecorder();
  private GameMode mode = GameMode.MODERN;

  @Test
  void reportsTheDecliningDistrictInTheWeekAfterTheYearTurns() {
    decline();

    advise(WEEKS_PER_YEAR + 1);

    assertThat(messages.getMessages()).containsExactly(MicropolisMessage.LAND_VALUE_DECLINING);
  }

  @Test
  void saysWhereTheDistrictIs() {
    decline();

    advise(WEEKS_PER_YEAR + 1);

    assertThat(messages.getMessageLocations()).containsExactly(new CityLocation(10, 14));
  }

  @Test
  void reportsItOnlyOnceAYear() {
    decline();

    for (int week = 1; week <= 2 * WEEKS_PER_YEAR; week++) {
      advise(week);
    }

    assertThat(messages.getMessages())
        .filteredOn(message -> message == MicropolisMessage.LAND_VALUE_DECLINING)
        .hasSize(2);
  }

  @Test
  void staysSilentInTheClassicMode() {
    mode = GameMode.CLASSIC;
    decline();

    advise(WEEKS_PER_YEAR + 1);

    assertThat(messages.getMessages()).doesNotContain(MicropolisMessage.LAND_VALUE_DECLINING);
  }

  private void decline() {
    years.fill(4, 6, 3, 3, 3);
  }

  private void advise(int cityTime) {
    CityEvents events = new CityEvents();
    events.subscribe(messages);
    new Advisor(
            new CityReadings(new Census(), new PowerTally(), new History(), years),
            new Demand(),
            new CityBudget(),
            events,
            rule -> false,
            () -> mode)
        .advise(new CityCondition(cityTime, 0, 0, 0, 0));
  }
}
