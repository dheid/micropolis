package micropolisj.presentation.client.chronicle;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.statistics.ChronicleEntry;
import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.presentation.client.text.HousingWording;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class HousingShortageChronicleTest {
  private static final List<ChronicleEntry> SOLVED =
      List.of(new ChronicleEntry(ChronicleEvent.HOUSING_SOLVED, 0));

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.US);
  }

  @Test
  void notesTheSolvedShortage() {
    assertThat(ChronicleLines.newestFirst(SOLVED, HousingWording.shortageIf(() -> true)))
        .extracting(ChronicleLine::text)
        .containsExactly("Solved a major problem: the housing shortage.");
  }

  @Test
  void notesTheSolvedCostsWithoutAShortage() {
    assertThat(ChronicleLines.newestFirst(SOLVED, HousingWording.costs()))
        .extracting(ChronicleLine::text)
        .containsExactly("Solved a major problem: housing costs.");
  }
}
