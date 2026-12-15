package micropolisj.subsystem.platform;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import javax.swing.JPanel;

/**
 * Lays out the rows of a panel with a {@link java.awt.GridBagLayout}, one constraint per column.
 */
public final class GridColumns {
  private final GridBagConstraints[] columns;

  public GridColumns(GridBagConstraints... columns) {
    this.columns = columns.clone();
  }

  /** The constraint of a column; the rows are set when cells are added. */
  public static GridBagConstraints column(int gridx, double weightx, int anchor, Insets insets) {
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridx = gridx;
    constraints.weightx = weightx;
    constraints.anchor = anchor;
    constraints.insets = insets;
    return constraints;
  }

  /** Adds the cells of a row to the panel, from the first column on. */
  public void addRow(JPanel panel, int row, Component... cells) {
    for (int i = 0; i < cells.length; i++) {
      add(panel, i, row, cells[i]);
    }
  }

  /** Adds one cell to a column, given by its index. */
  public void add(JPanel panel, int column, int row, Component cell) {
    columns[column].gridy = row;
    panel.add(cell, columns[column]);
  }
}
