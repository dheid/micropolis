package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.awt.Dimension;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JButton;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.platform.Spacing;
import org.junit.jupiter.api.Test;

/** The bar above the map. */
class StatusBarTest {

  private final DemandButton demand = new DemandButton(new DemandIndicator());
  private final SpeedControls speed = new SpeedControls(chosen -> {});
  private final StatusBar bar = new StatusBar(demand, new StatusPanel(), speed);

  private void layOut(int width) {
    bar.setSize(new Dimension(width, bar.getPreferredSize().height));
    bar.doLayout();
  }

  private JButton budgetButton() {
    String open = GuiStrings.STRINGS.getString("main.funds_tooltip");
    return Snapshot.parts(bar, JButton.class)
        .filter(button -> open.equals(button.getToolTipText()) && button.getIcon() != null)
        .findFirst()
        .orElseThrow();
  }

  @Test
  void opensTheBudgetWithItsIcon() {
    AtomicBoolean opened = new AtomicBoolean();
    bar.openBudgetWith(() -> opened.set(true));

    budgetButton().doClick();

    assertThat(opened).isTrue();
  }

  @Test
  void namesTheBudgetIconForScreenReaders() {
    assertThat(budgetButton().getAccessibleContext().getAccessibleName())
        .isEqualTo(GuiStrings.STRINGS.getString("main.funds_tooltip"));
  }

  @Test
  void putsTheBudgetIconJustLeftOfTheSpeedControls() {
    layOut(1280);
    JButton budget = budgetButton();

    assertThat(speed.getX() - (budget.getX() + budget.getWidth()))
        .isBetween(Spacing.length(4), Spacing.length(24));
  }

  @Test
  void putsTheSpeedControlsAtTheRightEnd() {
    layOut(1280);

    assertThat(speed.getX() + speed.getWidth()).isCloseTo(1280, within(Spacing.length(12)));
  }

  @Test
  void putsTheDemandIndicatorAtTheLeftEnd() {
    layOut(1280);

    assertThat(demand.getX()).isCloseTo(0, within(Spacing.length(12)));
  }
}
