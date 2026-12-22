package micropolisj.presentation.client.chronicle;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.statistics.ChronicleEntry;
import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.presentation.client.text.HousingWording;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ChronicleLinesTest {

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.US);
  }

  @Test
  void putsTheNewestMomentFirst() {
    List<ChronicleLine> lines =
        ChronicleLines.newestFirst(
            List.of(
                new ChronicleEntry(ChronicleEvent.FOUNDED, 0),
                new ChronicleEntry(ChronicleEvent.TORNADO, 101)),
            HousingWording.costs());

    assertThat(lines)
        .extracting(ChronicleLine::text)
        .containsExactly("Survived a tornado.", "The city was founded.");
  }

  @Test
  void datesAMomentByMonthAndYear() {
    List<ChronicleLine> lines =
        ChronicleLines.newestFirst(
            List.of(new ChronicleEntry(ChronicleEvent.TORNADO, 101)), HousingWording.costs());

    assertThat(lines).extracting(ChronicleLine::date).containsExactly("Feb 1902");
  }

  @Test
  void tellsTheSizeThatAMilestoneTook() {
    List<ChronicleLine> lines =
        ChronicleLines.newestFirst(
            List.of(new ChronicleEntry(ChronicleEvent.TOWN, 0)), HousingWording.costs());

    assertThat(lines).extracting(ChronicleLine::detail).containsExactly("2,000 citizens");
  }

  @Test
  void hasATextForEveryKindOfMoment() {
    List<ChronicleEntry> everyKind =
        Arrays.stream(ChronicleEvent.values()).map(event -> new ChronicleEntry(event, 0)).toList();

    assertThat(ChronicleLines.newestFirst(everyKind, HousingWording.costs()))
        .hasSize(ChronicleEvent.values().length)
        .noneMatch(line -> line.text().isBlank());
  }

  @Test
  void isCopiedAsOneLineOfText() {
    assertThat(new ChronicleLine("Feb 1908", "Became a town", "2,000 citizens").plainText())
        .isEqualTo("Feb 1908: Became a town (2,000 citizens)");
  }

  @Test
  void isCopiedWithoutEmptyParentheses() {
    assertThat(new ChronicleLine("Jun 1927", "Survived a tornado", "").plainText())
        .isEqualTo("Jun 1927: Survived a tornado");
  }
}
