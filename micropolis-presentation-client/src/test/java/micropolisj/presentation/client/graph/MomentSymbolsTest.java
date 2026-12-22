package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.statistics.ChronicleEvent;
import org.junit.jupiter.api.Test;

class MomentSymbolsTest {
  // one step of the curve is one pixel
  private static final PlotArea AREA = new PlotArea(0.0, 10.0, 120.0, 100.0);
  private static final double WIDTH = 10.0;

  private static GraphMoment moment(ChronicleEvent event, int step) {
    return new GraphMoment(event, step, (step + 1) / 120.0);
  }

  private static List<MomentSymbol> symbolsOf(GraphMoment... moments) {
    return MomentSymbols.over(List.of(moments), AREA, WIDTH);
  }

  @Test
  void drawsASymbolForEachMomentThatHasRoom() {
    assertThat(
            symbolsOf(moment(ChronicleEvent.TORNADO, 20), moment(ChronicleEvent.TAXES_RAISED, 40)))
        .extracting(MomentSymbol::sort)
        .containsExactly(MomentSort.DISASTER, MomentSort.DECISION);
  }

  @Test
  void drawsOneSymbolForMomentsCloserThanItsWidth() {
    assertThat(symbolsOf(moment(ChronicleEvent.CITY, 20), moment(ChronicleEvent.FLOOD, 25)))
        .hasSize(1);
  }

  @Test
  void showsTheMostImportantSortOfAGroup() {
    assertThat(symbolsOf(moment(ChronicleEvent.CITY, 20), moment(ChronicleEvent.FLOOD, 25)))
        .extracting(MomentSymbol::sort)
        .containsExactly(MomentSort.DISASTER);
  }

  @Test
  void keepsASymbolAtTheEndInsideThePlot() {
    assertThat(symbolsOf(moment(ChronicleEvent.FLOOD, 119)))
        .extracting(MomentSymbol::x)
        .containsExactly(115.0);
  }
}
