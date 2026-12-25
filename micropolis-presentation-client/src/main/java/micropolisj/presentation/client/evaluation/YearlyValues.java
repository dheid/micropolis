package micropolisj.presentation.client.evaluation;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.ToIntFunction;
import org.jspecify.annotations.Nullable;

/**
 * All measures of a city at its last two evaluations, kept in memory only. A trend is known once
 * two evaluations lie exactly one year apart, told by the city time; so a loaded city knows none,
 * and neither does one that went back in time.
 */
public final class YearlyValues {
  private static final int WEEKS_PER_YEAR = 48;

  private @Nullable Evaluation latest;
  private @Nullable Evaluation previous;

  /**
   * The values of a city, read now and at every evaluation from now on. The city holds on to them,
   * not they to the city, so they need no undoing.
   */
  public static YearlyValues follow(MeasuredCity city) {
    YearlyValues values = new YearlyValues();
    Runnable read = () -> values.record(city.time().getCityTime(), measure -> read(city, measure));
    read.run();
    city.events().subscribe(new EvaluationListener(read));
    return values;
  }

  private static int read(MeasuredCity city, CityMeasure measure) {
    return switch (measure) {
      case POPULATION -> city.evaluation().getCityPop();
      case CRIME -> city.averages().getCrimeAverage();
      case TRAFFIC -> city.averages().getTrafficAverage();
      case LAND_VALUE -> city.averages().getLandValueAverage();
      case POLLUTION -> city.averages().getPollutionAverage();
      case FUNDS -> city.budget().getTotalFunds();
    };
  }

  void record(int cityTime, ToIntFunction<CityMeasure> values) {
    Map<CityMeasure, Integer> read = new EnumMap<>(CityMeasure.class);
    for (CityMeasure measure : CityMeasure.values()) {
      read.put(measure, values.applyAsInt(measure));
    }
    Evaluation before = latest;
    boolean sameMoment = before != null && before.cityTime() == cityTime;
    if (!sameMoment) {
      previous = before;
    }
    // the first reading is of a city as it was loaded or founded, not of a year of it
    boolean first = before == null || (sameMoment && before.first());
    latest = new Evaluation(cityTime, read, first);
  }

  public MeasureStanding standing(CityMeasure measure) {
    Evaluation now = latest;
    if (now == null) {
      return new MeasureStanding(measure, 0, Trend.UNKNOWN);
    }
    int value = now.valueOf(measure);
    Evaluation lastYear = previous;
    if (lastYear == null
        || lastYear.first()
        || now.cityTime() - lastYear.cityTime() != WEEKS_PER_YEAR) {
      return new MeasureStanding(measure, value, Trend.UNKNOWN);
    }
    return new MeasureStanding(
        measure, value, Trend.between(measure, lastYear.valueOf(measure), value));
  }
}
