package micropolisj.presentation.client.forecast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.function.IntFunction;
import micropolisj.presentation.client.text.GameFormats;
import org.jspecify.annotations.Nullable;

/**
 * The rows of the card of a forecast. A change on which the copies did not agree is named as
 * unclear and its number left out, so that luck is never sold as an effect.
 */
public final class ForecastRows {
  private ForecastRows() {}

  public static List<ForecastRow> from(ForecastOutcome outcome, Locale locale) {
    String unclear =
        ResourceBundle.getBundle("strings.GuiStrings", locale).getString("preview.unclear");
    IntFunction<String> number = change -> GameFormats.change(change, locale);
    List<ForecastRow> rows = new ArrayList<>();
    for (ForecastMeasure measure : ForecastMeasure.values()) {
      // zones without power are only worth a row if the tool clearly changes their number
      if (measure != ForecastMeasure.UNPOWERED_ZONES || outcome.unpoweredZones().clear()) {
        IntFunction<String> format =
            measure == ForecastMeasure.FUNDS
                ? change -> GameFormats.fundsChange(change, locale)
                : number;
        rows.add(row(measure, around(measure, outcome), city(measure, outcome), format, unclear));
      }
    }
    return List.copyOf(rows);
  }

  private static @Nullable Difference around(ForecastMeasure measure, ForecastOutcome outcome) {
    Averages around = outcome.around();
    return switch (measure) {
      case LAND_VALUE -> around.landValue();
      case CRIME -> around.crime();
      case POLLUTION -> around.pollution();
      case POPULATION, FUNDS, UNPOWERED_ZONES -> null;
    };
  }

  private static Difference city(ForecastMeasure measure, ForecastOutcome outcome) {
    Averages city = outcome.city();
    return switch (measure) {
      case LAND_VALUE -> city.landValue();
      case CRIME -> city.crime();
      case POLLUTION -> city.pollution();
      case POPULATION -> outcome.population();
      case FUNDS -> outcome.funds();
      case UNPOWERED_ZONES -> outcome.unpoweredZones();
    };
  }

  private static ForecastRow row(
      ForecastMeasure measure,
      @Nullable Difference around,
      Difference city,
      IntFunction<String> format,
      String unclear) {
    return new ForecastRow(
        measure,
        around == null ? null : value(measure, around, format, unclear),
        value(measure, city, format, unclear));
  }

  private static ForecastValue value(
      ForecastMeasure measure, Difference change, IntFunction<String> format, String unclear) {
    if (!change.clear()) {
      return new ForecastValue(unclear, Verdict.UNCLEAR);
    }
    boolean worse = (change.median() > 0) == measure.isWorseWhenHigher();
    return new ForecastValue(format.apply(change.median()), worse ? Verdict.WORSE : Verdict.BETTER);
  }
}
