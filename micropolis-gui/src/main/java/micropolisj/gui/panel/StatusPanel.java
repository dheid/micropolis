package micropolisj.gui.panel;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.engine.Micropolis;
import micropolisj.engine.simulation.SimulationTime;
import micropolisj.gui.text.GameFormats;
import micropolisj.gui.text.GuiStrings;

/** Date, funds and population of the city. */
public final class StatusPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  private final JLabel date = new JLabel();
  private final JLabel funds = new JLabel();
  private final JLabel population = new JLabel();

  public StatusPanel() {
    super(new GridBagLayout());
    addRow(0, "main.date_label", date);
    addRow(1, "main.funds_label", funds);
    addRow(2, "main.population_label", population);
  }

  public void showCensus(SimulationTime time, int cityPopulation) {
    date.setText(GameFormats.date(time.getCityTime()));
    population.setText(
        NumberFormat.getInstance(Locale.getDefault(Locale.Category.FORMAT)).format(cityPopulation));
  }

  public void showFunds(Micropolis city) {
    funds.setText(GameFormats.funds(city.getBudget().getTotalFunds()));
  }

  private void addRow(int row, String labelKey, JLabel value) {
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
