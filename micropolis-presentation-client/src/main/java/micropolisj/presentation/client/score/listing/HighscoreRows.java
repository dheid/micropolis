package micropolisj.presentation.client.score.listing;

import java.time.format.DateTimeFormatter;
import java.time.format.DecimalStyle;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import micropolisj.gameplay.run.RunState;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.standing.Standing;
import micropolisj.presentation.client.score.standing.StandingTexts;
import micropolisj.presentation.client.score.standing.Standings;
import micropolisj.presentation.client.text.LocalizedNumbers;

/** The rows of one board and the sentences about one of them. */
final class HighscoreRows {

  private HighscoreRows() {}

  static List<HighscoreRow> rows(
      List<ScoreEntry> entries, ScoreCategory category, Optional<RunState> run) {
    Locale locale = LocalizedNumbers.gameLocale();
    DateTimeFormatter days =
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
            .withLocale(locale)
            .withDecimalStyle(DecimalStyle.of(locale));
    List<HighscoreRow> rows = new ArrayList<>(entries.size());
    List<Integer> values = values(entries);
    for (ScoreEntry entry : entries) {
      String rank = LocalizedNumbers.number(values.indexOf(entry.value()) + 1L);
      String value = StandingTexts.value(entry.value(), category);
      String city =
          entry.cityName().isEmpty() ? HighscoreLabels.text("highscore.unnamed") : entry.cityName();
      String date = days.format(entry.day());
      boolean thisCity = run.map(state -> state.id() == entry.runId()).orElse(false);
      String key = thisCity ? "highscore.row_this_city" : "highscore.row";
      rows.add(
          new HighscoreRow(
              rank,
              isRace(category) ? value : LocalizedNumbers.number(entry.value()),
              city,
              date,
              thisCity,
              HighscoreLabels.text(key, rank, value, city, date)));
    }
    return rows;
  }

  static List<String> standing(List<ScoreEntry> entries, int row, ScoreCategory category) {
    Standing standing = Standings.among(values(entries), entries.get(row).value(), category);
    List<String> sentences = new ArrayList<>();
    sentences.add(StandingTexts.place(standing));
    StandingTexts.best(standing).ifPresent(sentences::add);
    StandingTexts.next(standing, category).ifPresent(sentences::add);
    StandingTexts.share(standing).ifPresent(sentences::add);
    return sentences;
  }

  static boolean isRace(ScoreCategory category) {
    return switch (category) {
      case RACE_TO_10_000, RACE_TO_50_000, RACE_TO_100_000 -> true;
      case AFTER_10_YEARS, AFTER_25_YEARS, AFTER_50_YEARS, SCENARIO, WEEKLY -> false;
    };
  }

  private static List<Integer> values(List<ScoreEntry> entries) {
    return entries.stream().map(ScoreEntry::value).toList();
  }
}
