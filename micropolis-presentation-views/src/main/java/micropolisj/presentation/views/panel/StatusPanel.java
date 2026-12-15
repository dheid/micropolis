package micropolisj.presentation.views.panel;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.gameplay.economy.BudgetView;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.PixelArt;
import micropolisj.subsystem.platform.Spacing;

/** Name, date, funds and population of the city in one row. */
public final class StatusPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  /** Room between a value and the label of the next one. */
  private static final int GROUP_GAP = 16;

  /** Room between a label and its value. */
  private static final int VALUE_GAP = 4;

  private static final String BUDGET_ICON = "/grmony.png";

  private final JLabel name = new JLabel();
  private final JLabel date = new JLabel();
  private final JButton funds = new JButton();
  private final JLabel yearlyChange = new JLabel();
  private final JLabel population = new JLabel();
  private final JButton budget = budgetButton();

  public StatusPanel() {
    super(new GridBagLayout());
    DisplayButton.prepare(funds, "main.funds_tooltip");
    yearlyChange.setToolTipText(GuiStrings.STRINGS.getString("main.cash_flow_tooltip"));
    name.putClientProperty(FlatClientProperties.STYLE_CLASS, "semibold");
    name.setVisible(false);
    place(name, 0);
    addLabeled("main.date_label", date);
    addLabeled("main.funds_label", funds);
    place(yearlyChange, VALUE_GAP);
    place(budget, VALUE_GAP);
    addLabeled("main.population_label", population);
  }

  public void showCensus(SimulationTime time, int cityPopulation) {
    date.setText(GameFormats.date(time.getCityTime()));
    population.setText(
        NumberFormat.getInstance(Locale.getDefault(Locale.Category.FORMAT)).format(cityPopulation));
  }

  public void showFunds(BudgetView budget) {
    String amount = GameFormats.funds(budget.getTotalFunds());
    funds.setText(amount);
    funds
        .getAccessibleContext()
        .setAccessibleName(
            MessageFormat.format(GuiStrings.STRINGS.getString("main.funds_accessible"), amount));
    String change = GameFormats.fundsPerYear(budget.getCashFlow());
    yearlyChange.setText(change);
    yearlyChange
        .getAccessibleContext()
        .setAccessibleName(
            MessageFormat.format(
                GuiStrings.STRINGS.getString("main.cash_flow_accessible"), change));
  }

  /** Shows the name of the city, or none for a city that has no name yet. */
  public void showName(Optional<String> cityName) {
    name.setText(cityName.orElse(""));
    name.setVisible(cityName.isPresent());
  }

  /** Makes a click on the funds or on the budget icon run {@code openBudget}. */
  public void openBudgetWith(Runnable openBudget) {
    funds.addActionListener(event -> openBudget.run());
    budget.addActionListener(event -> openBudget.run());
  }

  /** The money icon of the classic game, which opens the budget like a click on the funds. */
  private static JButton budgetButton() {
    JButton button =
        new JButton(PixelArt.icon(new ImageIcon(StatusPanel.class.getResource(BUDGET_ICON))));
    button.putClientProperty(
        FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
    String open = GuiStrings.STRINGS.getString("main.funds_tooltip");
    button.setToolTipText(open);
    button.getAccessibleContext().setAccessibleName(open);
    return button;
  }

  private void addLabeled(String labelKey, JComponent value) {
    place(new JLabel(GuiStrings.STRINGS.getString(labelKey)), GROUP_GAP);
    place(value, VALUE_GAP);
  }

  /** Places the part after the one placed last, as the gridx of the constraint is relative. */
  private void place(JComponent part, int gapBefore) {
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridy = 0;
    constraints.insets = Spacing.insets(0, gapBefore, 0, 0);
    add(part, constraints);
  }
}
