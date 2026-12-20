package micropolisj.gameplay.statistics;

import static micropolisj.gameplay.statistics.ChronicleEvent.BUDGET_SURPLUS;
import static micropolisj.gameplay.statistics.ChronicleEvent.TORNADO;
import static micropolisj.gameplay.statistics.ChronicleEvent.TOWN;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ChronicleTest {

  private final Chronicle chronicle = new Chronicle();

  @Test
  void keepsAMomentWithItsDate() {
    chronicle.enter(TOWN, 100);

    assertThat(chronicle.getEntries()).containsExactly(new ChronicleEntry(TOWN, 100));
  }

  @Test
  void recordsAUniqueMomentOnce() {
    chronicle.enter(TOWN, 100);
    chronicle.enter(TOWN, 900);

    assertThat(chronicle.getEntries()).containsExactly(new ChronicleEntry(TOWN, 100));
  }

  @Test
  void recordsARepeatingMomentOnlyOnceAYear() {
    chronicle.enter(TORNADO, 100);
    chronicle.enter(TORNADO, 147);

    assertThat(chronicle.getEntries()).hasSize(1);
  }

  @Test
  void recordsARepeatingMomentAgainAfterAYear() {
    chronicle.enter(TORNADO, 100);
    chronicle.enter(TORNADO, 148);

    assertThat(chronicle.getEntries()).hasSize(2);
  }

  @Test
  void leavesOutWhatHappenedBeforeItWasKept() {
    chronicle.markPast(TOWN);
    chronicle.enter(TOWN, 100);

    assertThat(chronicle.getEntries()).isEmpty();
  }

  @Test
  void dropsTheOldestRepeatingMomentWhenFull() {
    chronicle.enter(TOWN, 0);
    for (int year = 1; year <= Chronicle.MAX_ENTRIES; year++) {
      chronicle.enter(TORNADO, year * 48);
    }

    assertThat(chronicle.getEntries())
        .hasSize(Chronicle.MAX_ENTRIES)
        .startsWith(new ChronicleEntry(TOWN, 0), new ChronicleEntry(TORNADO, 96));
  }

  @Test
  void recordsTheSurplusThatEndsALoss() {
    chronicle.noteCashFlow(-10, 48);
    chronicle.noteCashFlow(25, 96);

    assertThat(chronicle.getEntries()).containsExactly(new ChronicleEntry(BUDGET_SURPLUS, 96));
  }

  @Test
  void recordsNoSurplusWithoutALossBefore() {
    chronicle.noteCashFlow(25, 96);

    assertThat(chronicle.getEntries()).isEmpty();
  }

  @Test
  void restoresTheContentOfAnotherChronicle() {
    chronicle.enter(TOWN, 100);
    chronicle.noteCashFlow(-10, 120);
    Chronicle restored = new Chronicle();

    restored.restore(chronicle.getContent());

    assertThat(restored.getContent()).isEqualTo(chronicle.getContent());
  }
}
