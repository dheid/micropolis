package micropolisj.presentation.views.panel;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.function.Consumer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.PixelArt;
import micropolisj.subsystem.platform.Spacing;

/**
 * The row above the map with the numbers of the whole city: demand, name, date, funds and
 * population on the left, the speed on the right.
 */
public final class StatusBar extends JPanel {
  private static final long serialVersionUID = 1L;

  /** Room between the parts of the bar. */
  private static final int GAP = 8;

  private static final String BUDGET_ICON = "/game-images/icons/grmony.png";

  /** Opens the budget with a click on the funds. */
  private final transient Consumer<Runnable> fundsOpening;

  private final JButton budget = budgetButton();

  public StatusBar(DemandButton demand, StatusPanel status, SpeedControls speed) {
    super(new GridBagLayout());
    fundsOpening = status::openBudgetWith;
    setBorder(Spacing.border(2, GAP, 2, GAP));
    place(demand, 0, 0.0);
    place(status, 1, 0.0);
    // the space between pushes the speed to the right end
    place(new JPanel(), 2, 1.0);
    place(budget, 3, 0.0);
    place(speed, 4, 0.0);
  }

  /** Makes a click on the funds or on the budget icon run {@code openBudget}. */
  public void openBudgetWith(Runnable openBudget) {
    fundsOpening.accept(openBudget);
    budget.addActionListener(event -> openBudget.run());
  }

  /** The money icon of the classic game, which opens the budget like a click on the funds. */
  private static JButton budgetButton() {
    JButton button =
        new JButton(PixelArt.icon(new ImageIcon(StatusBar.class.getResource(BUDGET_ICON))));
    button.putClientProperty(
        FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
    String open = GuiStrings.STRINGS.getString("main.funds_tooltip");
    button.setToolTipText(open);
    button.getAccessibleContext().setAccessibleName(open);
    return button;
  }

  private void place(JComponent part, int column, double weight) {
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridx = column;
    constraints.weightx = weight;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.insets = Spacing.insets(0, column == 0 ? 0 : GAP, 0, 0);
    add(part, constraints);
  }
}
