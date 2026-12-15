package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.util.Random;
import javax.swing.AbstractButton;
import micropolisj.gameplay.City;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

class EvaluationPaneTest {

  private static void clickButtons(Component c) {
    if (c instanceof AbstractButton button) {
      button.doClick();
    }
    if (c instanceof Container container) {
      for (Component child : container.getComponents()) {
        clickButtons(child);
      }
    }
  }

  @Test
  void dismissingTheEvaluationHidesIt() {
    EvaluationPane pane = CityPanels.evaluationPane(new City(new Random(1)));

    clickButtons(pane);

    assertThat(pane.isVisible()).isFalse();
  }
}
