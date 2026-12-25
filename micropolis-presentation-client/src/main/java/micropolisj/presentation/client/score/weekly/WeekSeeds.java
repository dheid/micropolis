package micropolisj.presentation.client.score.weekly;

import com.google.common.hash.Hashing;
import com.google.common.primitives.Longs;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.Locale;
import java.util.function.LongPredicate;
import java.util.stream.LongStream;

/**
 * The name, the level and the seeds of a week, all computed from the date; {@code
 * docs/HIGHSCORES.md} describes them for programs in other languages.
 */
final class WeekSeeds {

  /** The first day of 2026-W52, the week in which the map of the week appeared. */
  static final LocalDate FIRST_DAY = LocalDate.of(2026, 12, 21);

  /** How many seeds a week has, so that one of them can give a map with enough land. */
  private static final int TRIES = 20;

  private static final int LEVELS = 3;

  private WeekSeeds() {}

  /** The ISO week of the day, such as {@code 2027-W03}. */
  static String nameOf(LocalDate day) {
    return String.format(
        Locale.ROOT,
        "%04d-W%02d",
        day.get(IsoFields.WEEK_BASED_YEAR),
        day.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
  }

  /** The difficulty of the week of the day. */
  static int levelOf(LocalDate day) {
    return day.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR) % LEVELS;
  }

  static long seedOf(String week, int attempt) {
    String text = "micropolis-weekly-" + week + "-" + attempt;
    return Longs.fromByteArray(Hashing.sha256().hashString(text, StandardCharsets.UTF_8).asBytes());
  }

  /** The first seed of the week that fits, or the last one if none does. */
  static long choose(String week, LongPredicate fits) {
    return seeds(week, TRIES - 1).filter(fits).findFirst().orElse(seedOf(week, TRIES - 1));
  }

  /** Whether any try of the week has this seed, which needs no map. */
  static boolean isSeedOf(String week, long seed) {
    return seeds(week, TRIES).anyMatch(candidate -> candidate == seed);
  }

  private static LongStream seeds(String week, int count) {
    return LongStream.range(0, count).map(attempt -> seedOf(week, Math.toIntExact(attempt)));
  }
}
