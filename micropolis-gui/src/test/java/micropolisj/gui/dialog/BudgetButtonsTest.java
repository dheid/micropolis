package micropolisj.gui.dialog;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.AbstractButton;
import javax.swing.JCheckBox;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import micropolisj.engine.CityOptions;
import micropolisj.engine.Micropolis;
import micropolisj.engine.economy.CityBudget;
import micropolisj.engine.setting.Speed;
import micropolisj.gui.text.GuiStrings;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** The buttons and options at the foot of the budget. */
class BudgetButtonsTest {
  private static final String CONTINUE = "budgetdlg.continue";

  private static <T extends Component> List<T> find(Container root, Class<T> type) {
    List<T> found = new ArrayList<>();
    for (Component c : root.getComponents()) {
      if (type.isInstance(c)) {
        found.add(type.cast(c));
      }
      if (c instanceof Container container) {
        found.addAll(find(container, type));
      }
    }
    return found;
  }

  private static Micropolis city() {
    Micropolis city = new Micropolis(new Random(5));
    for (int i = 0; i < 600; i++) {
      city.getSimulation().step().animate();
    }
    return city;
  }

  private static AbstractButton button(BudgetPanel panel, String key) {
    String label = GuiStrings.STRINGS.getString(key);
    return find(panel, AbstractButton.class).stream()
        .filter(b -> label.equals(b.getText()))
        .findFirst()
        .orElseThrow();
  }

  @Test
  void offersApplyAsTheDefaultButton() {
    BudgetPanel panel = CityPanels.budgetPanel(city(), () -> {});

    assertThat(panel.getApplyButton()).isSameAs(button(panel, CONTINUE));
  }

  @Test
  void resetRestoresTheOriginalValues() {
    Micropolis city = city();
    int originalTax = city.getBudget().getCityTax();
    BudgetPanel panel = CityPanels.budgetPanel(city, () -> {});
    find(panel, JSpinner.class).get(0).setValue(originalTax + 3);
    find(panel, JSlider.class).forEach(s -> s.setValue(10));

    button(panel, "budgetdlg.reset").doClick();

    assertThat(city.getBudget())
        .extracting(CityBudget::getCityTax, CityBudget::getRoadPercent)
        .containsExactly(originalTax, 1.0);
  }

  @Test
  void continueAppliesTheOptions() {
    Micropolis city = city();
    BudgetPanel panel = CityPanels.budgetPanel(city, () -> {});
    List<JCheckBox> boxes = find(panel, JCheckBox.class);
    boolean autoBudget = city.getSettings().getOptions().autoBudget();
    boxes.get(0).setSelected(!autoBudget);
    boxes.get(1).setSelected(true);

    button(panel, CONTINUE).doClick();

    assertThat(city.getSettings().getOptions())
        .extracting(CityOptions::autoBudget, CityOptions::simSpeed)
        .containsExactly(!autoBudget, Speed.PAUSED);
  }

  @Test
  void continueCloses() {
    AtomicInteger closed = new AtomicInteger();
    BudgetPanel panel = CityPanels.budgetPanel(city(), closed::incrementAndGet);

    button(panel, CONTINUE).doClick();

    assertThat(closed).hasValue(1);
  }

  @Test
  void continueResumesAPausedGameWhenUnchecked() {
    Micropolis city = city();
    city.getSettings().setSpeed(Speed.PAUSED);
    BudgetPanel panel = CityPanels.budgetPanel(city, () -> {});
    find(panel, JCheckBox.class).get(1).setSelected(false);

    button(panel, CONTINUE).doClick();

    assertThat(city.getSettings().getOptions().simSpeed()).isEqualTo(Speed.NORMAL);
  }
}
