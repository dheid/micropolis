package micropolisj.gameplay.statistics;

import static micropolisj.gameplay.statistics.ChronicleEvent.TAXES_LOWERED;
import static micropolisj.gameplay.statistics.ChronicleEvent.TAXES_RAISED;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class TaxChronicleTest {

  private final Chronicle chronicle = new Chronicle();

  @Test
  void recordsARaiseSinceTheYearBefore() {
    chronicle.noteTaxRate(7, 48);
    chronicle.noteTaxRate(9, 96);

    assertThat(chronicle.getEntries()).containsExactly(new ChronicleEntry(TAXES_RAISED, 96));
  }

  @Test
  void recordsACutInTheYearAfterARaise() {
    chronicle.noteTaxRate(7, 48);
    chronicle.noteTaxRate(9, 96);
    chronicle.noteTaxRate(6, 144);

    assertThat(chronicle.getEntries())
        .containsExactly(
            new ChronicleEntry(TAXES_RAISED, 96), new ChronicleEntry(TAXES_LOWERED, 144));
  }

  @Test
  void leavesAnUnchangedRateOut() {
    chronicle.noteTaxRate(7, 48);
    chronicle.noteTaxRate(7, 96);

    assertThat(chronicle.getEntries()).isEmpty();
  }

  @Test
  void onlyRemembersTheRateAfterForgetting() {
    chronicle.noteTaxRate(7, 48);
    chronicle.forgetTaxRate();
    chronicle.noteTaxRate(9, 96);

    assertThat(chronicle.getEntries()).isEmpty();
  }

  @Test
  void knowsTheCodesOfCityFiles() {
    assertThat(
            List.of(
                ChronicleEvent.ofCode(40).orElseThrow(), ChronicleEvent.ofCode(41).orElseThrow()))
        .containsExactly(TAXES_RAISED, TAXES_LOWERED);
  }
}
