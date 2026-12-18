package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.Test;

class DisplayButtonTest {
  private final AbstractButton demand = new DemandButton(new DemandIndicator());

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
  void enterPressesTheDemandGauge() {
    List<String> opened = new ArrayList<>();
    demand.addActionListener(event -> opened.add("evaluation"));

    pressEnter(demand);

    assertThat(opened).containsExactly("evaluation");
  }
}
