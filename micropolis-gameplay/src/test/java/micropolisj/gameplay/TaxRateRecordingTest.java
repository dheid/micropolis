package micropolisj.gameplay;

import static micropolisj.gameplay.statistics.ChronicleEvent.TAXES_LOWERED;
import static micropolisj.gameplay.statistics.ChronicleEvent.TAXES_RAISED;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.ChronicleEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TaxRateRecordingTest {

  private final City city = TownFixture.flatCity(1);

  @BeforeEach
  void playModern() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getBudget().setCityTax(7);
  }

  private void runTo(int week) {
    while (city.getSimulation().time().getCityTime() <= week) {
      TownFixture.tick(city, 1);
    }
  }

  /** Sets the rate after the given week and runs to the end of the other. */
  private void taxFrom(int week, int rate, int until) {
    runTo(week);
    city.getBudget().setCityTax(rate);
    runTo(until);
  }

  private List<ChronicleEntry> taxEntries() {
    return city.getHistory().getChronicle().getEntries().stream()
        .filter(e -> e.event() == TAXES_RAISED || e.event() == TAXES_LOWERED)
        .toList();
  }

  @Test
  void recordsARaiseWithTheTimeOfTheYearlyWork() {
    taxFrom(50, 9, 96);

    assertThat(taxEntries()).containsExactly(new ChronicleEntry(TAXES_RAISED, 96));
  }

  @Test
  void leavesTheFirstYearOfANewCityOut() {
    taxFrom(2, 9, 48);

    assertThat(taxEntries()).isEmpty();
  }

  @Test
  void leavesTheFirstYearOfALoadedCityOut() throws IOException {
    runTo(50);
    byte[] file = city.getStorage().toBytes();
    runTo(96);
    city.getStorage().open(new ByteArrayInputStream(file));

    taxFrom(52, 9, 96);

    assertThat(taxEntries()).isEmpty();
  }

  @Test
  void leavesTheClassicModeOut() {
    city.getSettings().setMode(GameMode.CLASSIC);

    taxFrom(50, 9, 96);

    assertThat(taxEntries()).isEmpty();
  }

  @Test
  void forgetsTheRateOfBeforeTheClassicMode() {
    runTo(48);
    city.getSettings().setMode(GameMode.CLASSIC);
    taxFrom(60, 9, 144);
    city.getSettings().setMode(GameMode.MODERN);

    runTo(192);

    assertThat(taxEntries()).isEmpty();
  }

  @Test
  void aCheckpointKeepsTheRateOfTheYearBefore() {
    runTo(50);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    runTo(96);
    city.getStorage().getCheckpoints().restore(checkpoint);

    taxFrom(52, 9, 96);

    assertThat(taxEntries()).containsExactly(new ChronicleEntry(TAXES_RAISED, 96));
  }
}
