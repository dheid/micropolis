package micropolisj.presentation.client.score.listing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Function;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.gameplay.run.RunAid;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.LocalizedBundle;
import micropolisj.presentation.client.text.LocalizedNumbers;
import org.jspecify.annotations.Nullable;

/** What is known about one result of a board; what an older file lacks is left out. */
public final class ResultStory {

  private static final double PERCENT_SCALE = 0.01;

  private static final ResourceBundle CITY_STRINGS = new LocalizedBundle("strings.CityStrings");

  private ResultStory() {}

  static ResultDetails told(List<ScoreEntry> entries, int row) {
    ScoreEntry entry = entries.get(row);
    RunFacts facts = entry.facts();
    return new ResultDetails(
        HighscoreLabels.cityName(entry),
        facts == null ? List.of() : cityRows(facts),
        facts == null ? "" : HighscoreLabels.version(facts.gameVersion()),
        aids(entry),
        CourseCharts.drawn(entries, row),
        ChallengeMessages.challenging(entry));
  }

  /** What the city was like when the result was reached, as far as the facts tell. */
  public static List<DetailRow> cityRows(RunFacts facts) {
    List<DetailRow> rows = new ArrayList<>();
    add(rows, "stats-population", written(facts.population(), LocalizedNumbers::number));
    add(rows, "highscore.detail.score", written(facts.rating(), LocalizedNumbers::number));
    add(rows, "highscore.detail.approval", written(facts.approval(), ResultStory::percent));
    add(rows, "highscore.detail.disasters", written(facts.disasters(), ResultStory::disasters));
    add(rows, "main.funds_label", written(facts.funds(), GameFormats::funds));
    add(rows, "budgetdlg.debt", written(facts.debt(), GameFormats::funds));
    add(rows, "budgetdlg.tax_rate_hdr", written(facts.taxRate(), ResultStory::percent));
    add(rows, "highscore.detail.worst_problem", problem(facts.worstProblem()));
    return rows;
  }

  private static void add(List<DetailRow> rows, String label, @Nullable String value) {
    if (value != null) {
      rows.add(new DetailRow(HighscoreLabels.text(label), value));
    }
  }

  private static @Nullable String written(
      @Nullable Integer number, Function<Integer, String> writer) {
    return number == null ? null : writer.apply(number);
  }

  private static String percent(int whole) {
    return LocalizedNumbers.percent(PERCENT_SCALE * whole);
  }

  /** The chronicle may miss a disaster, so the count promises no exact number. */
  private static String disasters(int noted) {
    return noted == 0
        ? HighscoreLabels.text("highscore.detail.disasters.none")
        : HighscoreLabels.text("highscore.detail.disasters.noted", noted);
  }

  /** The problem in words, or nothing for one that only a newer game knows. */
  private static @Nullable String problem(@Nullable String name) {
    return Arrays.stream(CityProblem.values())
        .filter(problem -> problem.name().equals(name))
        .findFirst()
        .map(problem -> CITY_STRINGS.getString("problem." + problem.name()))
        .orElse(null);
  }

  /** The aids in words; whether there were any at all says the choice above the list. */
  private static List<String> aids(ScoreEntry entry) {
    return Optional.ofNullable(entry.facts())
        .map(RunFacts::aids)
        .map(used -> used.stream().map(ResultStory::aid).toList())
        .orElse(List.of());
  }

  private static String aid(RunAid aid) {
    return HighscoreLabels.text("highscore.aid." + aid.name());
  }
}
