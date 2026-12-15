package micropolisj.presentation.views.panel;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.gameplay.economy.BudgetView;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;

/** Date, funds and population of the city. */
public final class StatusPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  private final JLabel date = new JLabel();
  private final JButton funds = new JButton();
  private final JLabel population = new JLabel();

  public StatusPanel() {
    super(new GridBagLayout());
    DisplayButton.prepare(funds, "main.funds_tooltip");
    addRow(0, "main.date_label", date);
    addRow(1, "main.funds_label", funds);
    addRow(2, "main.population_label", population);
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
  }

  /** Makes a click on the funds run {@code openBudget}. */
  public void openBudgetWith(Runnable openBudget) {
    funds.addActionListener(event -> openBudget.run());
  }

  private void addRow(int row, String labelKey, JComponent value) {
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = row;
    constraints.weightx = 1.0;
    constraints.weighty = 1.0;
    constraints.anchor = GridBagConstraints.LINE_START;
    add(new JLabel(GuiStrings.STRINGS.getString(labelKey)), constraints);

    constraints.gridx = 1;
    constraints.weightx = 0.0;
    constraints.anchor = GridBagConstraints.LINE_END;
    add(value, constraints);
  }
}
