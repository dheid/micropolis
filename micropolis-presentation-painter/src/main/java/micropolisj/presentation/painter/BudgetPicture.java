package micropolisj.presentation.painter;

import java.awt.GridLayout;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.presentation.client.budget.BalanceColumn;
import micropolisj.presentation.client.budget.BalanceTable;
import micropolisj.presentation.client.budget.BudgetModel;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Spacing;

/**
 * The numbers of the budget as plain tables: the playtest shows what the budget form of the game
 * says, not its controls.
 */
final class BudgetPicture {
  private static final int TAX_COLUMNS = 3;
  private static final int FUND_COLUMNS = 4;

  private BudgetPicture() {}

  static JComponent create(BudgetModel model, BalanceTable balance) {
    JPanel picture = new JPanel();
    picture.setLayout(new BoxLayout(picture, BoxLayout.PAGE_AXIS));
    picture.setBorder(Spacing.border(8, 8, 8, 8));
    picture.add(grid(TAX_COLUMNS, taxCells(model)));
    picture.add(grid(FUND_COLUMNS, fundCells(model)));
    picture.add(balanceGrid(balance));
    return picture;
  }

  private static List<String> taxCells(BudgetModel model) {
    return List.of(
        "",
        text("budgetdlg.tax_rate_hdr"),
        text("budgetdlg.annual_receipts_hdr"),
        text("budgetdlg.tax_revenue"),
        percent(model.getTaxRate()),
        model.getTaxRevenueText());
  }

  private static List<String> fundCells(BudgetModel model) {
    return List.of(
        "",
        text("budgetdlg.funding_level_hdr"),
        text("budgetdlg.requested_hdr"),
        text("budgetdlg.allocation_hdr"),
        text("budgetdlg.road_fund"),
        percent(model.getRoadPercent()),
        model.getRoadRequestText(),
        model.getRoadAllocationText(),
        text("budgetdlg.police_fund"),
        percent(model.getPolicePercent()),
        model.getPoliceRequestText(),
        model.getPoliceAllocationText(),
        text("budgetdlg.fire_fund"),
        percent(model.getFirePercent()),
        model.getFireRequestText(),
        model.getFireAllocationText());
  }

  private static JComponent balanceGrid(BalanceTable balance) {
    List<BalanceColumn> columns = balance.columns();
    int rows = columns.get(0).cells().size() + 1;
    String[][] cells = new String[rows][columns.size()];
    for (int column = 0; column < columns.size(); column++) {
      cells[0][column] = columns.get(column).header();
      for (int row = 1; row < rows; row++) {
        cells[row][column] = columns.get(column).cells().get(row - 1);
      }
    }
    return grid(columns.size(), List.of(cells).stream().flatMap(r -> List.of(r).stream()).toList());
  }

  private static JComponent grid(int columns, List<String> cells) {
    JPanel grid = new JPanel(new GridLayout(0, columns, Spacing.length(8), Spacing.length(2)));
    grid.setBorder(Spacing.border(4, 0, 4, 0));
    cells.forEach(cell -> grid.add(new JLabel(cell)));
    return grid;
  }

  private static String percent(int value) {
    return value + " %";
  }

  private static String text(String key) {
    return GuiStrings.STRINGS.getString(key);
  }
}
