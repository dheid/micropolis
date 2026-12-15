package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.Test;

class DisplayButtonTest {
  private static final String BUDGET = "budget";

  private final StatusPanel status = new StatusPanel();
  private final AbstractButton funds = fundsOf(status);
  private final AbstractButton demand = new DemandButton(new DemandIndicator());

  private static AbstractButton fundsOf(StatusPanel panel) {
    return Arrays.stream(panel.getComponents())
        .filter(AbstractButton.class::isInstance)
        .map(AbstractButton.class::cast)
        .findFirst()
        .orElseThrow();
  }

  private static void pressEnter(JComponent display) {
    Object name =
        display
            .getInputMap(JComponent.WHEN_FOCUSED)
            .get(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0));
    display
        .getActionMap()
        .get(name)
        .actionPerformed(new ActionEvent(display, ActionEvent.ACTION_PERFORMED, null));
  }

  @Test
  void clickingTheFundsOpensTheBudget() {
    List<String> opened = new ArrayList<>();
    status.openBudgetWith(() -> opened.add(BUDGET));

    funds.doClick(0);

    assertThat(opened).containsExactly(BUDGET);
  }

  @Test
  void enterOnTheFundsOpensTheBudget() {
    List<String> opened = new ArrayList<>();
    status.openBudgetWith(() -> opened.add(BUDGET));

    pressEnter(funds);

    assertThat(opened).containsExactly(BUDGET);
  }

  @Test
  void enterPressesTheDemandGauge() {
    List<String> opened = new ArrayList<>();
    demand.addActionListener(event -> opened.add("evaluation"));

    pressEnter(demand);

    assertThat(opened).containsExactly("evaluation");
  }
}
