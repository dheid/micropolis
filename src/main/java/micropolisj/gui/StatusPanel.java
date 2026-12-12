package micropolisj.gui;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.text.NumberFormat;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.engine.Micropolis;

/** Date, funds and population of the city. */
final class StatusPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  private final JLabel date = new JLabel();
  private final JLabel funds = new JLabel();
  private final JLabel population = new JLabel();

  StatusPanel() {
    super(new GridBagLayout());
    addRow(0, "main.date_label", date);
    addRow(1, "main.funds_label", funds);
    addRow(2, "main.population_label", population);
  }

  void showCensus(Micropolis city) {
    date.setText(GameFormats.date(city.getCityTime()));
    population.setText(NumberFormat.getInstance().format(city.getCityPopulation()));
  }

  void showFunds(Micropolis city) {
    funds.setText(GameFormats.funds(city.getBudget().getTotalFunds()));
  }

  private void addRow(int row, String labelKey, JLabel value) {
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = row;
    constraints.weightx = 1.0;
    constraints.weighty = 1.0;
    constraints.anchor = GridBagConstraints.LINE_START;
    add(new JLabel(MainWindow.strings.getString(labelKey)), constraints);

    constraints.gridx = 1;
    constraints.weightx = 0.0;
    constraints.anchor = GridBagConstraints.LINE_END;
    add(value, constraints);
  }
}
