package micropolisj.presentation.views.dialog;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.subsystem.platform.Spacing;

/** A column of the "new city" window: its rows from top to bottom, all of the same width. */
final class StackedPanel extends JPanel {
  /** The row kept free for what is put on top later. */
  private static final int TOP_ROW = 0;

  private int nextRow = TOP_ROW + 1;

  StackedPanel() {
    super(new GridBagLayout());
  }

  /** A heading that names the task of the rows below it. */
  static JLabel heading(String text) {
    JLabel heading = new JLabel(text);
    heading.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
    return heading;
  }

  void addRow(JComponent row, int gapAbove) {
    add(row, constraints(takeRow(), gapAbove, 0));
  }

  /** Puts a row above all others, followed by a gap. */
  void addTopRow(JComponent row, int gapBelow) {
    GridBagConstraints constraints = constraints(TOP_ROW, 0, 0);
    constraints.insets = Spacing.insets(0, 0, gapBelow, 0);
    add(row, constraints);
  }

  /** Takes up the spare height, so that the rows below end up at the bottom. */
  void addGlue() {
    add(Box.createGlue(), constraints(takeRow(), 0, 1));
  }

  /** Adds a row that keeps its own width at the right edge. */
  void addTrailingRow(JComponent row, int gapAbove) {
    GridBagConstraints constraints = constraints(takeRow(), gapAbove, 0);
    constraints.fill = GridBagConstraints.NONE;
    constraints.anchor = GridBagConstraints.LINE_END;
    add(row, constraints);
  }

  private int takeRow() {
    int row = nextRow;
    nextRow = row + 1;
    return row;
  }

  private static GridBagConstraints constraints(int row, int gapAbove, double weight) {
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = row;
    constraints.weightx = 1;
    constraints.weighty = weight;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.insets = Spacing.insets(gapAbove, 0, 0, 0);
    return constraints;
  }
}
