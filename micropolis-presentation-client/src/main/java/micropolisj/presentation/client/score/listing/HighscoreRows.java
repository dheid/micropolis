package micropolisj.presentation.client.score.listing;

import java.time.format.DateTimeFormatter;
import java.time.format.DecimalStyle;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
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
      List<ScoreEntry> entries,
      ScoreCategory category,
      Optional<RunState> run,
      Function<ScoreEntry, Optional<String>> online) {
    DateTimeFormatter days = days();
    List<HighscoreRow> rows = new ArrayList<>(entries.size());
    List<Integer> values = values(entries);
    for (ScoreEntry entry : entries) {
      String rank = LocalizedNumbers.number(values.indexOf(entry.value()) + 1L);
      String value = StandingTexts.value(entry.value(), category);
      String city = HighscoreLabels.cityName(entry);
      String date = days.format(entry.day());
      boolean thisCity = run.map(state -> state.id() == entry.runId()).orElse(false);
      String key = thisCity ? "highscore.row_this_city" : "highscore.row";
      String state = online.apply(entry).orElse("");
      rows.add(
          new HighscoreRow(
              rank,
              category.isRace() ? value : LocalizedNumbers.number(entry.value()),
              city,
              date,
              thisCity,
              state,
              spoken(HighscoreLabels.text(key, rank, value, city, date), state)));
    }
    return rows;
  }

  private static String spoken(String row, String online) {
    return online.isEmpty() ? row : HighscoreLabels.text("highscore.row_online", row, online);
  }

  /** How the list and the details write a day. */
  static DateTimeFormatter days() {
    Locale locale = LocalizedNumbers.gameLocale();
    return DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        .withLocale(locale)
        .withDecimalStyle(DecimalStyle.of(locale));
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

  private static List<Integer> values(List<ScoreEntry> entries) {
    return entries.stream().map(ScoreEntry::value).toList();
  }
}
