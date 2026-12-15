package micropolisj.presentation.views.dialog;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.ActionEvent;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.KeyStroke;
import micropolisj.gameplay.City;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** Taking back the changes made in the budget form. */
class BudgetPanelCancelTest {

  /** A road funding that is no whole percentage, which the slider cannot show. */
  private static final double FINE_FUNDING = 0.555;

  private final City city = new City(new Random(5));
  private final AtomicInteger closed = new AtomicInteger();

  private BudgetPanel changedPanel() {
    city.getBudget().setRoadPercent(FINE_FUNDING);
    BudgetPanel panel = CityPanels.budgetPanel(city, closed::incrementAndGet);
    Snapshot.parts(panel, JSpinner.class).forEach(s -> s.setValue(12));
    Snapshot.parts(panel, JSlider.class).forEach(s -> s.setValue(10));
    return panel;
  }

  private static void pressEscape(BudgetPanel panel) {
    panel
        .getActionForKeyStroke(KeyStroke.getKeyStroke("ESCAPE"))
        .actionPerformed(new ActionEvent(panel, ActionEvent.ACTION_PERFORMED, null));
  }

  @Test
  void resetRestoresFundingThatIsNoWholePercentage() {
    BudgetPanel panel = changedPanel();
    String reset = GuiStrings.STRINGS.getString("budgetdlg.reset");

    Snapshot.parts(panel, JButton.class)
        .filter(button -> reset.equals(button.getText()))
        .forEach(JButton::doClick);

    assertThat(city.getBudget().getRoadPercent()).isEqualTo(FINE_FUNDING);
  }

  @Test
  void escapeRevertsTaxRateAndFunding() {
    int tax = city.getBudget().getCityTax();

    pressEscape(changedPanel());

    assertThat(city.getBudget())
        .extracting(CityBudget::getCityTax, CityBudget::getRoadPercent, CityBudget::getFirePercent)
        .containsExactly(tax, FINE_FUNDING, 1.0);
  }

  @Test
  void escapeDropsTheOptions() {
    boolean autoBudget = city.getSettings().getOptions().autoBudget();
    BudgetPanel panel = changedPanel();
    Snapshot.parts(panel, JCheckBox.class).forEach(box -> box.setSelected(!autoBudget));

    pressEscape(panel);

    assertThat(city.getSettings().getOptions().autoBudget()).isEqualTo(autoBudget);
  }

  @Test
  void escapeCloses() {
    pressEscape(changedPanel());

    assertThat(closed).hasValue(1);
  }
}
