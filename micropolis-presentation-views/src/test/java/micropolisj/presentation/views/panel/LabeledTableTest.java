package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.JLabel;
import micropolisj.subsystem.platform.Spacing;
import org.junit.jupiter.api.Test;

/** The table of labels and values in the narrow side panel. */
class LabeledTableTest {
  private static final int WIDEST = 240;

  @Test
  void leavesRoomForTheWidestValueOfAllRows() {
    LabeledTable table = new LabeledTable(WIDEST);

    table.addRow("Current score of the city:", new JLabel("0"));
    table.addRow("Level:", new JLabel("A rather wide value"));

    assertThat(table.getPreferredSize().width).isLessThanOrEqualTo(Spacing.length(WIDEST));
  }

  @Test
  void wrapsALongLabelInsteadOfGrowingWider() {
    LabeledTable table = new LabeledTable(WIDEST);

    table.addRow("Assessed value of everything in the city ".repeat(3), new JLabel("$1,234,567"));

    assertThat(table.getPreferredSize().width).isLessThanOrEqualTo(Spacing.length(WIDEST));
  }
}
