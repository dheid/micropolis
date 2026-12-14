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
import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.UIManager;
import micropolisj.engine.Micropolis;
import micropolisj.engine.setting.Speed;
import micropolisj.gui.platform.Snapshot;
import micropolisj.gui.text.GuiStrings;
import org.junit.jupiter.api.Test;

class BudgetPanelTest {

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
      city.animate();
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
  void balanceShowsTheLastTwoYears() {
    Micropolis city = new Micropolis(new Random(5));
    for (int i = 0; i < 200_000 && city.getFinancialHistory().size() < 3; i++) {
      city.animate();
    }
    assertThat(city.getFinancialHistory().size()).isGreaterThanOrEqualTo(3);

    int labelsWithoutHistory =
        find(new BudgetPanel(new Micropolis(new Random(5)), () -> {}), JLabel.class).size();

    BudgetPanel panel = new BudgetPanel(city, () -> {});

    assertThat(find(panel, JLabel.class)).hasSizeGreaterThan(labelsWithoutHistory);
  }

  @Test
  void changingTheTaxRateUpdatesTheEngine() {
    Micropolis city = city();
    BudgetPanel panel = new BudgetPanel(city, () -> {});
    find(panel, JSpinner.class).get(0).setValue(12);
    assertThat(city.getBudget().getCityTax()).isEqualTo(12);
  }

  @Test
  void movingASliderChangesAFundingPercentage() {
    Micropolis city = city();
    BudgetPanel panel = new BudgetPanel(city, () -> {});
    List<JSlider> sliders = find(panel, JSlider.class);
    sliders.forEach(s -> s.setValue(40));
    assertThat(city.getBudget().getRoadPercent()).isEqualTo(0.4);
    assertThat(city.getBudget().getFirePercent()).isEqualTo(0.4);
    assertThat(city.getBudget().getPolicePercent()).isEqualTo(0.4);
  }

  @Test
  void offersApplyAsTheDefaultButton() {
    BudgetPanel panel = new BudgetPanel(city(), () -> {});

    assertThat(panel.getApplyButton()).isSameAs(button(panel, "budgetdlg.continue"));
  }

  @Test
  void resetRestoresTheOriginalValues() {
    Micropolis city = city();
    int originalTax = city.getBudget().getCityTax();
    BudgetPanel panel = new BudgetPanel(city, () -> {});
    find(panel, JSpinner.class).get(0).setValue(originalTax + 3);
    find(panel, JSlider.class).forEach(s -> s.setValue(10));

    button(panel, "budgetdlg.reset").doClick();

    assertThat(city.getBudget().getCityTax()).isEqualTo(originalTax);
    assertThat(city.getBudget().getRoadPercent()).isEqualTo(1.0);
  }

  @Test
  void continueAppliesTheOptionsAndCloses() {
    Micropolis city = city();
    AtomicInteger closed = new AtomicInteger();
    BudgetPanel panel = new BudgetPanel(city, closed::incrementAndGet);
    List<JCheckBox> boxes = find(panel, JCheckBox.class);
    boolean autoBudget = city.getOptions().autoBudget();
    boxes.get(0).setSelected(!autoBudget);
    boxes.get(1).setSelected(true);

    button(panel, "budgetdlg.continue").doClick();

    assertThat(city.getOptions().autoBudget()).isEqualTo(!autoBudget);
    assertThat(city.getOptions().simSpeed()).isEqualTo(Speed.PAUSED);
    assertThat(closed).hasValue(1);

    boxes.get(1).setSelected(false);
    button(panel, "budgetdlg.continue").doClick();
    assertThat(city.getOptions().simSpeed()).isEqualTo(Speed.NORMAL);
  }

  @Test
  void columnHeadersAreFourthLevelHeadings() {
    String text = GuiStrings.STRINGS.getString("budgetdlg.period_ending");
    BudgetPanel panel = new BudgetPanel(new Micropolis(new Random(5)), () -> {});

    assertThat(
            Snapshot.parts(panel, JLabel.class)
                .filter(label -> text.equals(label.getText()))
                .findFirst()
                .orElseThrow()
                .getFont())
        .isEqualTo(UIManager.getFont("h4.font"));
  }
}
