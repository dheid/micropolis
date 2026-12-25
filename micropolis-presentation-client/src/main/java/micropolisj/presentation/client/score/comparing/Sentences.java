package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Wording.number;
import static micropolisj.presentation.client.score.comparing.Wording.text;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DecimalStyle;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.reading.BoardView;
import micropolisj.presentation.client.score.reading.ListProblem;
import micropolisj.presentation.client.score.reading.OwnStanding;
import micropolisj.presentation.client.score.standing.StandingTexts;
import micropolisj.presentation.client.text.LocalizedNumbers;
import org.jspecify.annotations.Nullable;

/** What the view says above the rows: where the own result stands and how old the list is. */
final class Sentences {

  private static final double PERCENT_SCALE = 0.01;

  private Sentences() {}

  static List<String> summary(BoardView list, ScoreCategory category) {
    if (!list.known()) {
      return List.of();
    }
    if (list.count() == 0) {
      return List.of(text("highscore.online.empty"));
    }
    OwnStanding own = list.own();
    Integer place = own == null ? null : own.place();
    if (own == null || place == null) {
      String count = number(list.count());
      return List.of(text("highscore.online.entries", list.count(), count));
    }
    List<String> sentences = new ArrayList<>();
    sentences.add(standing(own, place));
    Integer missing = own.toNext();
    if (missing != null) {
      sentences.add(text("highscore.online.next", StandingTexts.value(missing, category)));
    }
    return List.copyOf(sentences);
  }

  private static String standing(OwnStanding own, int place) {
    String key = own.listed() ? "highscore.online.place" : "highscore.online.would";
    Integer top = own.topPercent();
    String rank = number(place);
    String count = number(own.count());
    if (top == null) {
      return text(key, rank, count);
    }
    return text(key + ".top", rank, count, LocalizedNumbers.percent(PERCENT_SCALE * top));
  }

  /**
   * @param asked whether a list was asked for
   */
  static List<String> status(@Nullable BoardView list, boolean asked, Clock clock) {
    if (list == null) {
      return asked ? List.of(text("highscore.online.loading")) : List.of();
    }
    List<String> lines = new ArrayList<>();
    ListProblem problem = list.problem();
    if (problem != null) {
      lines.add(problem(problem));
    }
    Instant readAt = list.readAt();
    if (list.known() && readAt != null) {
      lines.addAll(age(readAt, list, clock));
    } else if (list.loading()) {
      lines.add(text("highscore.online.loading"));
    } else if (problem != null) {
      lines.add(text("highscore.online.shown.none"));
    }
    return List.copyOf(lines);
  }

  /** How old the shown list is, and whether a newer one is on its way. */
  private static List<String> age(Instant readAt, BoardView list, Clock clock) {
    String key = list.problem() == null ? "highscore.online.as_of" : "highscore.online.shown.old";
    String since = text(key, time(readAt, clock));
    return list.loading() ? List.of(since, text("highscore.online.newer")) : List.of(since);
  }

  static String problem(ListProblem problem) {
    return text("highscore.online.problem." + problem.name());
  }

  /** The time of day, with the date if it is not today. */
  private static String time(Instant instant, Clock clock) {
    ZonedDateTime local = instant.atZone(clock.getZone());
    Locale locale = LocalizedNumbers.gameLocale();
    DateTimeFormatter format =
        local.toLocalDate().equals(LocalDate.now(clock))
            ? DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
            : DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT);
    return format.withLocale(locale).withDecimalStyle(DecimalStyle.of(locale)).format(local);
  }
}
