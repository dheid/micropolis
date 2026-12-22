package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.statistics.ChronicleEntry;
import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.presentation.client.chronicle.ChronicleLines;
import micropolisj.presentation.client.text.HousingWording;
import org.junit.jupiter.api.Test;

class MomentLinesTest {
  private final List<GraphMoment> moments =
      List.of(
          new GraphMoment(ChronicleEvent.TORNADO, 0, 0.25),
          new GraphMoment(ChronicleEvent.TAXES_RAISED, 100, 0.5));

  @Test
  void listsTheNewestMomentFirstWithItsSort() {
    assertThat(MomentLines.newestFirst(moments, HousingWording.costs()))
        .extracting(MomentLine::sort)
        .containsExactly(MomentSort.DECISION, MomentSort.DISASTER);
  }

  @Test
  void readsTheLinesOfTheChronicle() {
    assertThat(MomentLines.newestFirst(moments, HousingWording.costs()))
        .extracting(MomentLine::line)
        .isEqualTo(
            ChronicleLines.newestFirst(
                List.of(
                    new ChronicleEntry(ChronicleEvent.TORNADO, 0),
                    new ChronicleEntry(ChronicleEvent.TAXES_RAISED, 100)),
                HousingWording.costs()));
  }
}
