package micropolisj.presentation.views.dialog;

import static micropolisj.presentation.views.dialog.NewCityPanelTest.find;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import micropolisj.gameplay.City;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

class ScenarioPanelTest {
  private final List<Scenario> started = new ArrayList<>();
  private final List<String> cancelled = new ArrayList<>();
  private final ScenarioPanel panel =
      CityPanels.scenarioPanel(
          () -> new City(new Random(1)), started::add, () -> cancelled.add("cancel"));

  private JList<?> list() {
    return find(panel, JList.class).get(0);
  }

  private JButton button(String key) {
    String label = GuiStrings.STRINGS.getString(key);
    return find(panel, JButton.class).stream()
        .filter(b -> label.equals(b.getText()))
        .findFirst()
        .orElseThrow();
  }

  @Test
  void listsEveryScenario() {
    assertThat(list().getModel().getSize()).isEqualTo(Scenario.values().length);
  }

  @Test
  void startsTheSelectedScenario() {
    list().setSelectedValue(Scenario.BERN, false);

    button("scenarios.open").doClick();

    assertThat(started).containsExactly(Scenario.BERN);
  }

  @Test
  void cancelsWithoutStartingOne() {
    button("welcome.cancel").doClick();

    assertThat(cancelled).hasSize(1);
  }

  @Test
  void escapeCancels() {
    Object name =
        panel
            .getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .get(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0));

    panel.getActionMap().get(name).actionPerformed(new ActionEvent(panel, 0, ""));

    assertThat(cancelled).hasSize(1);
  }

  @Test
  void startIsTheDefaultButton() {
    JRootPane rootPane = new JRootPane();

    panel.makeStartTheDefaultButtonOf(rootPane);

    assertThat(rootPane.getDefaultButton()).isSameAs(button("scenarios.open"));
  }

  @Test
  void listIsNamedForScreenReaders() {
    assertThat(list().getAccessibleContext().getAccessibleName())
        .isEqualTo(GuiStrings.STRINGS.getString("scenarios.list"));
  }
}
