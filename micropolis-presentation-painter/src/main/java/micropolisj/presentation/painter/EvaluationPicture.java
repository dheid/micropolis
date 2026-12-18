package micropolisj.presentation.painter;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.IntSupplier;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.presentation.client.evaluation.EvaluationModel;
import micropolisj.presentation.client.evaluation.ProblemRow;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * The evaluation of a city as the playtest draws it: the texts of the side panel in the same order,
 * a label on the left and its value on the right of each row.
 */
final class EvaluationPicture {
  private static final ResourceBundle GUI_STRINGS = GuiStrings.STRINGS;
  private static final int SHOWN_PROBLEMS = 4;
  private static final int WIDTH = 240;

  private EvaluationPicture() {}

  static JComponent create(EvaluationView evaluation, IntSupplier gameLevel) {
    EvaluationModel model = new EvaluationModel(evaluation, gameLevel);
    JPanel table = new JPanel();
    table.setLayout(new BoxLayout(table, BoxLayout.Y_AXIS));
    table.add(new JLabel(GUI_STRINGS.getString("public-opinion")));
    table.add(new JLabel(GUI_STRINGS.getString("public-opinion-1")));
    addRow(table, GUI_STRINGS.getString("public-opinion-yes"), model.getYesText());
    addRow(table, GUI_STRINGS.getString("public-opinion-no"), model.getNoText());
    addProblems(table, model.getProblems());
    table.add(new JLabel(GUI_STRINGS.getString("statistics-head")));
    addRow(table, GUI_STRINGS.getString("stats-population"), model.getPopulationText());
    addRow(table, GUI_STRINGS.getString("stats-net-migration"), model.getMigrationText());
    addRow(table, GUI_STRINGS.getString("stats-assessed-value"), model.getAssessedValueText());
    addRow(table, GUI_STRINGS.getString("stats-category"), model.getCityClassText());
    addRow(table, GUI_STRINGS.getString("stats-game-level"), model.getGameLevelText());
    table.add(new JLabel(GUI_STRINGS.getString("city-score-head")));
    addRow(table, GUI_STRINGS.getString("city-score-current"), model.getScoreText());
    addRow(table, GUI_STRINGS.getString("city-score-change"), model.getScoreChangeText());
    table.setPreferredSize(new Dimension(WIDTH, table.getPreferredSize().height));
    return table;
  }

  private static void addProblems(JPanel table, List<ProblemRow> problems) {
    for (ProblemRow problem : problems.subList(0, Math.min(SHOWN_PROBLEMS, problems.size()))) {
      addRow(table, problem.name(), problem.votesText());
    }
  }

  private static void addRow(JPanel table, String label, String value) {
    JPanel row = new JPanel(new BorderLayout());
    row.add(new JLabel(label), BorderLayout.WEST);
    row.add(new JLabel(value), BorderLayout.EAST);
    table.add(row);
  }
}
