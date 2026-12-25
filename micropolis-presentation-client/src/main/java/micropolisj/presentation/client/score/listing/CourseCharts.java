package micropolisj.presentation.client.score.listing;

import com.google.common.collect.Iterables;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.text.LocalizedNumbers;

/** The chart of the course of a result beside that of the best of its board. */
final class CourseCharts {

  private CourseCharts() {}

  /** The chart for the row, or nothing for a result without a course. */
  static Optional<CourseChart> drawn(List<ScoreEntry> entries, int row) {
    List<Integer> own = entries.get(row).course();
    if (own.isEmpty()) {
      return Optional.empty();
    }
    // the best itself has one line, which is called so
    List<Integer> best = row == 0 ? List.of() : entries.getFirst().course();
    String ownName =
        HighscoreLabels.text(row == 0 ? "highscore.chart.best" : "highscore.chart.this");
    String bestName = HighscoreLabels.text("highscore.chart.best");
    List<String> sentences = new ArrayList<>();
    sentences.add(sentence(ownName, own));
    if (!best.isEmpty()) {
      sentences.add(sentence(bestName, best));
    }
    int top = 0;
    for (int points : Iterables.concat(own, best)) {
      top = Math.max(top, points);
    }
    return Optional.of(
        new CourseChart(
            HighscoreLabels.text("highscore.chart.title"),
            own,
            best,
            ownName,
            bestName,
            LocalizedNumbers.number(top),
            year(1),
            year(Math.max(own.size(), best.size())),
            sentences));
  }

  private static String year(int year) {
    return HighscoreLabels.text("highscore.chart.year", year);
  }

  private static String sentence(String name, List<Integer> course) {
    String first = points(course.getFirst());
    return course.size() == 1
        ? HighscoreLabels.text("highscore.chart.sentence_one", name, first)
        : HighscoreLabels.text(
            "highscore.chart.sentence", name, first, points(course.getLast()), course.size());
  }

  private static String points(int points) {
    return HighscoreLabels.text("highscore.points", points);
  }
}
