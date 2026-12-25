package micropolisj.presentation.client.score.listing;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.weekly.WeeklyTexts;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.MenuKeySuffix;
import org.jspecify.annotations.Nullable;

/** The names of the choices and of their options. */
public final class HighscoreLabels {

  private HighscoreLabels() {}

  static HighscoreChoice choice(List<ScoreBoard> boards, ScoreBoard chosen, ScoreFilter filter) {
    List<ScoreBoard> options = BoardChoices.options(boards, chosen, filter);
    int index = 0;
    while (!filter.isSame(options.get(index), chosen)) {
      index++;
    }
    List<String> names = options.stream().map(option -> name(filter, option)).toList();
    return new HighscoreChoice(filter, label(filter), names, index);
  }

  /** A day as the lists and the details of the highscores write it. */
  public static String day(LocalDate day) {
    return HighscoreRows.days().format(day);
  }

  static String cityName(ScoreEntry entry) {
    return entry.cityName().isEmpty() ? text("highscore.unnamed") : entry.cityName();
  }

  static String text(String key, Object... arguments) {
    String pattern = GuiStrings.STRINGS.getString(key);
    // only a text with placeholders is a pattern; in any other one an apostrophe stays
    String worded = arguments.length == 0 ? pattern : MessageFormat.format(pattern, arguments);
    return key.startsWith("menu.") ? MenuKeySuffix.removedFrom(worded) : worded;
  }

  private static String label(ScoreFilter filter) {
    return text(
        switch (filter) {
          case CATEGORY -> "highscore.filter.category";
          case MODE -> "menu.options.mode";
          case DIFFICULTY -> "menu.difficulty";
          case AIDS -> "highscore.filter.aids";
        });
  }

  private static String name(ScoreFilter filter, ScoreBoard board) {
    return switch (filter) {
      case CATEGORY -> category(board);
      case MODE -> text("menu.options.mode." + board.mode().name().toLowerCase(Locale.ROOT));
      case DIFFICULTY -> text("menu.difficulty." + board.level());
      case AIDS -> text(board.aided() ? "highscore.aids.with" : "highscore.aids.without");
    };
  }

  /** The name of what the board measures, with the scenario or the week it is for. */
  public static String category(ScoreBoard board) {
    String key = "highscore.category." + board.category();
    // a scenario of a later version keeps the key it has in the file
    return switch (board.category()) {
      case SCENARIO -> text(key, scenarioName(board.subject()));
      case WEEKLY ->
          text(key, new WeeklyTexts(GuiStrings.STRINGS, Locale.getDefault()).week(board.subject()));
      default -> text(key);
    };
  }

  private static String scenarioName(String key) {
    return Arrays.stream(Scenario.values())
        .filter(scenario -> scenario.getKey().equals(key))
        .map(Scenario::getTitle)
        .findFirst()
        .orElse(key);
  }

  /** The version of the game in words, empty for one that is not known. */
  public static String version(@Nullable String number) {
    return number == null ? "" : text("highscore.detail.version.number", number);
  }
}
