package micropolisj.gameplay;

import static micropolisj.gameplay.statistics.ChronicleEvent.FIRST_AIRPORT;
import static micropolisj.gameplay.statistics.ChronicleEvent.FOUNDED;
import static micropolisj.gameplay.statistics.ChronicleEvent.TORNADO;
import static micropolisj.gameplay.statistics.ChronicleEvent.TOWN;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.statistics.ChronicleEntry;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class ChronicleRecordingTest {

  private final City city = TownFixture.flatCity(1);

  private List<ChronicleEntry> entriesAfterWeeks(int weeks) {
    while (city.getSimulation().time().getCityTime() < weeks) {
      TownFixture.tick(city, 1);
    }
    return city.getHistory().getChronicle().getEntries();
  }

  @Test
  void aNewCityRecordsItsFounding() {
    assertThat(entriesAfterWeeks(5)).containsExactly(new ChronicleEntry(FOUNDED, 0));
  }

  @Test
  void recordsADisasterWithItsDate() {
    city.getDisasters().tornado();

    assertThat(city.getHistory().getChronicle().getEntries())
        .containsExactly(new ChronicleEntry(TORNADO, 0));
  }

  @Test
  void recordsAPopulationMilestone() {
    city.getCityEvents().cityMessage(MicropolisMessage.POP_2K_REACHED, null);

    assertThat(city.getHistory().getChronicle().getEntries())
        .containsExactly(new ChronicleEntry(TOWN, 0));
  }

  @Test
  void leavesAdviceOut() {
    city.getCityEvents().cityMessage(MicropolisMessage.NEED_ROADS, null);

    assertThat(city.getHistory().getChronicle().getEntries()).isEmpty();
  }

  @Test
  void recordsTheFirstAirport() {
    TownFixture.buildOk(city, MicropolisTool.AIRPORT, 40, 40);

    assertThat(entriesAfterWeeks(9)).extracting(ChronicleEntry::event).contains(FIRST_AIRPORT);
  }
}
