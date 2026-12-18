package micropolisj.presentation.client.status;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import micropolisj.presentation.client.text.GameFormats;

/**
 * The longest forms of the values of the status bar in the player's locale, so that a front end can
 * keep room for them and nothing moves while the values change.
 *
 * @param dates the date in every month of a year of four digits
 * @param funds the funds
 * @param cashFlows the change of the funds in a year, as gain and loss
 * @param populations the population
 */
public record LongestValues(
    List<String> dates, List<String> funds, List<String> cashFlows, List<String> populations) {
  private static final int MONTHS = 12;
  private static final int WEEKS_PER_MONTH = 4;
  private static final int WEEKS_PER_YEAR = MONTHS * WEEKS_PER_MONTH;
  // figures of a tabular font are equally wide, and 8888 is a year of four digits
  private static final int WIDE_YEAR = 8888;
  private static final int WIDE_POPULATION = 888_888_888;

  public LongestValues {
    dates = List.copyOf(dates);
    funds = List.copyOf(funds);
    cashFlows = List.copyOf(cashFlows);
    populations = List.copyOf(populations);
  }

  public static LongestValues ofDefaultLocale() {
    int january = (WIDE_YEAR - 1900) * WEEKS_PER_YEAR;
    return new LongestValues(
        IntStream.range(0, MONTHS)
            .mapToObj(month -> GameFormats.date(january + month * WEEKS_PER_MONTH))
            .toList(),
        List.of(GameFormats.funds(Integer.MIN_VALUE)),
        List.of(
            GameFormats.fundsChange(Integer.MAX_VALUE),
            GameFormats.fundsChange(-Integer.MAX_VALUE)),
        List.of(
            NumberFormat.getInstance(Locale.getDefault(Locale.Category.FORMAT))
                .format(WIDE_POPULATION)));
  }
}
