package micropolisj.presentation.client.score;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.base.Enums;
import com.google.common.base.Splitter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;

/**
 * The path of a board in the online lists, {@code <category>/<subject or none>/<mode>/<level>},
 * such as {@code after-10-years/none/modern/medium}: the names in lower case with {@code -} for
 * {@code _}. Only unaided results have one ({@code docs/HIGHSCORES.md}).
 */
public final class BoardPath {

  private static final String NO_SUBJECT = "none";

  /** Category, subject, mode and level. */
  private static final int PARTS = 4;

  private static final Pattern WEEK_PART = Pattern.compile("[0-9]{4}-w[0-9]{2}");

  private BoardPath() {}

  /**
   * The path of a board.
   *
   * @throws IllegalArgumentException for a board of aided results
   */
  public static String write(ScoreBoard board) {
    checkArgument(!board.aided(), "no path for aided results");
    String subject = board.subject().isEmpty() ? NO_SUBJECT : board.subject();
    return String.join(
        "/",
        name(board.category().name()),
        name(subject),
        name(board.mode().name()),
        name(new ScoreLevelName().convert(board.level()).name()));
  }

  /** The board of a path, empty for anything that {@link #write} does not give. */
  public static Optional<ScoreBoard> read(String path) {
    List<String> parts = Splitter.on('/').limit(PARTS + 1).splitToList(path);
    if (parts.size() != PARTS) {
      return Optional.empty();
    }
    return constant(ScoreCategory.class, parts.get(0)).flatMap(category -> board(category, parts));
  }

  private static Optional<ScoreBoard> board(ScoreCategory category, List<String> parts) {
    Optional<String> subject = subject(category, parts.get(1));
    Optional<GameMode> mode = constant(GameMode.class, parts.get(2));
    Optional<ScoreLevel> level = constant(ScoreLevel.class, parts.get(3));
    if (subject.isEmpty() || mode.isEmpty() || level.isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(
        new ScoreBoard(
            category, subject.get(), mode.get(), level.get().getNumber(), /* aided= */ false));
  }

  private static Optional<String> subject(ScoreCategory category, String part) {
    if (category == ScoreCategory.SCENARIO) {
      return constant(Scenario.class, part).map(Scenario::getKey);
    }
    if (category == ScoreCategory.WEEKLY) {
      return week(part);
    }
    return NO_SUBJECT.equals(part) ? Optional.of("") : Optional.empty();
  }

  private static Optional<String> week(String part) {
    if (!WEEK_PART.matcher(part).matches()) {
      return Optional.empty();
    }
    String week = part.toUpperCase(Locale.ROOT);
    try {
      // refuses a week that its year does not have
      LocalDate.parse(week + "-1", DateTimeFormatter.ISO_WEEK_DATE);
    } catch (DateTimeParseException e) {
      return Optional.empty();
    }
    return Optional.of(week);
  }

  private static <E extends Enum<E>> Optional<E> constant(Class<E> type, String part) {
    return Enums.getIfPresent(type, part.replace('-', '_').toUpperCase(Locale.ROOT))
        .toJavaUtil()
        .filter(constant -> name(constant.name()).equals(part));
  }

  private static String name(String text) {
    return text.toLowerCase(Locale.ROOT).replace('_', '-');
  }
}
