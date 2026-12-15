package micropolisj.presentation.views.panel;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.subsystem.platform.GridColumns;
import micropolisj.subsystem.platform.Spacing;

/**
 * A column of labels and a column of values, with headings and texts over both columns, which wrap
 * instead of widening the table, so that the values line up in a narrow panel.
 */
final class LabeledTable extends JPanel {
  private static final String HEADING = "h3";

  /** Room between the columns and around the table. */
  private static final int GAP = 6;

  /** Room below a text over both columns. */
  private static final int BELOW_TEXT = 2;

  private final int widest;
  private final GridColumns columns =
      new GridColumns(
          GridColumns.column(0, 1.0, GridBagConstraints.LINE_START, Spacing.insets(0, GAP, 0, GAP)),
          GridColumns.column(1, 0.0, GridBagConstraints.LINE_END, Spacing.insets(0, 0, 0, GAP)));
  private int rows;

  /** The values of the rows, whose widest decides the width of their column. */
  private final List<JComponent> values = new ArrayList<>();

  /**
   * @param widest the width in pixels (enlarged with the interface) that texts over both columns
   *     wrap at
   */
  LabeledTable(int widest) {
    super(new GridBagLayout());
    this.widest = widest;
  }

  /** Adds a heading of a section, {@code gapAbove} pixels below the rows before. */
  void addHeading(String text, int gapAbove) {
    JLabel heading = WrappedLabel.plain(text, widest - 2 * GAP);
    heading.putClientProperty(FlatClientProperties.STYLE_CLASS, HEADING);
    addWide(heading, gapAbove);
  }

  /** Adds a text over both columns, {@code gapAbove} pixels below the rows before. */
  void addText(String text, int gapAbove) {
    addWide(WrappedLabel.plain(text, widest - 2 * GAP), gapAbove);
  }

  /** Adds a row of a label with the given text, which wraps to leave room for the values. */
  void addRow(String label, JComponent value) {
    addRow(WrappedLabel.plain(label, this::labelWidth), value);
  }

  /** Adds a row of a label and its value. */
  void addRow(JComponent label, JComponent value) {
    values.add(value);
    columns.addRow(this, rows, label, value);
    rows++;
  }

  /** The room the column of labels leaves for the widest value. */
  private int labelWidth() {
    int widestValue = 0;
    for (JComponent value : values) {
      widestValue = Math.max(widestValue, value.getPreferredSize().width);
    }
    return Math.max(0, Spacing.length(widest - 3 * GAP) - widestValue);
  }

  private void addWide(JComponent cell, int gapAbove) {
    GridBagConstraints constraints =
        GridColumns.column(
            0, 1.0, GridBagConstraints.LINE_START, Spacing.insets(gapAbove, GAP, BELOW_TEXT, GAP));
    constraints.gridy = rows;
    constraints.gridwidth = 2;
    add(cell, constraints);
    rows++;
  }
}
