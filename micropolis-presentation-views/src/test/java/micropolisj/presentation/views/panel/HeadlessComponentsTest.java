package micropolisj.presentation.views.panel;

import static micropolisj.testing.HeadlessRendering.city;
import static micropolisj.testing.HeadlessRendering.paintsContent;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.testing.CityPanels;
import micropolisj.testing.CityReplacement;
import org.junit.jupiter.api.Test;

/** Renders the panels of the sidebar and below the map into images; needs no display. */
class HeadlessComponentsTest {

  private static DemandIndicator indicator() {
    DemandIndicator indicator = new DemandIndicator();
    CityReplacement.show(indicator, city());
    indicator.demandChanged();
    return indicator;
  }

  @Test
  void demandIndicatorPaints() {
    assertThat(paintsContent(indicator())).isTrue();
  }

  @Test
  void demandIndicatorHasAFixedSize() {
    DemandIndicator indicator = indicator();

    assertThat(indicator)
        .extracting(DemandIndicator::getMinimumSize, DemandIndicator::getMaximumSize)
        .containsOnly(indicator.getPreferredSize());
  }

  @Test
  void evaluationPaneShowsEvaluation() {
    EvaluationPane pane = CityPanels.evaluationPane(city());
    pane.evaluationChanged();
    CityReplacement.show(pane, city());

    assertThat(paintsContent(pane)).isTrue();
  }

  @Test
  void graphsPanePaintsEveryGraph() {
    GraphsPane pane = CityPanels.graphsPane(city());
    pane.censusChanged();
    CityReplacement.show(pane, city());

    assertThat(paintsContent(pane)).isTrue();
  }
}
