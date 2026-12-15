package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

class GridColumnsTest {

  private static final Insets INSETS = new Insets(1, 2, 3, 4);

  private final JPanel panel = new JPanel(new GridBagLayout());
  private final GridColumns columns =
      new GridColumns(
          GridColumns.column(0, 0, GridBagConstraints.WEST, INSETS),
          GridColumns.column(1, 1, GridBagConstraints.EAST, INSETS));

  private GridBagConstraints constraintsOf(Component cell) {
    return ((GridBagLayout) panel.getLayout()).getConstraints(cell);
  }

  @Test
  void columnKeepsItsPosition() {
    assertThat(GridColumns.column(3, 0, GridBagConstraints.WEST, INSETS).gridx).isEqualTo(3);
  }

  @Test
  void columnKeepsItsWeight() {
    assertThat(GridColumns.column(0, 0.5, GridBagConstraints.WEST, INSETS).weightx).isEqualTo(0.5);
  }

  @Test
  void columnKeepsItsAnchor() {
    assertThat(GridColumns.column(0, 0, GridBagConstraints.EAST, INSETS).anchor)
        .isEqualTo(GridBagConstraints.EAST);
  }

  @Test
  void columnKeepsItsInsets() {
    assertThat(GridColumns.column(0, 0, GridBagConstraints.WEST, INSETS).insets).isEqualTo(INSETS);
  }

  @Test
  void addPlacesTheCellInTheRowOfTheCall() {
    JLabel cell = new JLabel("cell");

    columns.add(panel, 1, 4, cell);

    assertThat(constraintsOf(cell).gridy).isEqualTo(4);
  }

  @Test
  void addPlacesTheCellInTheColumnGiven() {
    JLabel cell = new JLabel("cell");

    columns.add(panel, 1, 4, cell);

    assertThat(constraintsOf(cell).gridx).isEqualTo(1);
  }

  @Test
  void addRowFillsTheColumnsFromTheFirstOn() {
    JLabel first = new JLabel("first");
    JLabel second = new JLabel("second");

    columns.addRow(panel, 2, first, second);

    assertThat(constraintsOf(second).gridx).isEqualTo(1);
  }

  @Test
  void addRowUsesOneRowForAllCells() {
    JLabel first = new JLabel("first");
    JLabel second = new JLabel("second");

    columns.addRow(panel, 2, first, second);

    assertThat(constraintsOf(first).gridy).isEqualTo(constraintsOf(second).gridy);
  }

  @Test
  void laterRowsDoNotMoveEarlierCells() {
    JLabel early = new JLabel("early");
    columns.add(panel, 0, 0, early);

    columns.add(panel, 0, 1, new JLabel("late"));

    assertThat(constraintsOf(early).gridy).isZero();
  }
}
