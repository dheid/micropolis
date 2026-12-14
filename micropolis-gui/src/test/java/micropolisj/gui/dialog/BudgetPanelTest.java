package micropolisj.gui.dialog;

import static com.google.common.base.Preconditions.checkState;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.UIManager;
import micropolisj.engine.Micropolis;
import micropolisj.gui.platform.Snapshot;
import micropolisj.gui.text.GuiStrings;
import micropolisj.testing.CityPanels;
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
      city.getSimulation().step().animate();
    }
    return city;
  }

  private static Micropolis cityWithHistory() {
    Micropolis city = new Micropolis(new Random(5));
    for (int i = 0; i < 200_000 && city.getBudget().getHistory().size() < 3; i++) {
      city.getSimulation().step().animate();
    }
    checkState(city.getBudget().getHistory().size() >= 3);
    return city;
  }

  @Test
  void balanceShowsTheLastTwoYears() {
    Micropolis city = cityWithHistory();
    int labelsWithoutHistory =
        find(CityPanels.budgetPanel(new Micropolis(new Random(5)), () -> {}), JLabel.class).size();

    BudgetPanel panel = CityPanels.budgetPanel(city, () -> {});

    assertThat(find(panel, JLabel.class)).hasSizeGreaterThan(labelsWithoutHistory);
  }

  @Test
  void changingTheTaxRateUpdatesTheEngine() {
    Micropolis city = city();
    BudgetPanel panel = CityPanels.budgetPanel(city, () -> {});
    find(panel, JSpinner.class).get(0).setValue(12);
    assertThat(city.getBudget().getCityTax()).isEqualTo(12);
  }

  @Test
  void movingASliderChangesAFundingPercentage() {
    Micropolis city = city();
    BudgetPanel panel = CityPanels.budgetPanel(city, () -> {});
    List<JSlider> sliders = find(panel, JSlider.class);
    sliders.forEach(s -> s.setValue(40));
    assertThat(
            List.of(
                city.getBudget().getRoadPercent(),
                city.getBudget().getFirePercent(),
                city.getBudget().getPolicePercent()))
        .containsOnly(0.4);
  }

  @Test
  void columnHeadersAreFourthLevelHeadings() {
    String text = GuiStrings.STRINGS.getString("budgetdlg.period_ending");
    BudgetPanel panel = CityPanels.budgetPanel(new Micropolis(new Random(5)), () -> {});

    assertThat(
            Snapshot.parts(panel, JLabel.class)
                .filter(label -> text.equals(label.getText()))
                .findFirst()
                .orElseThrow()
                .getFont())
        .isEqualTo(UIManager.getFont("h4.font"));
  }
}
