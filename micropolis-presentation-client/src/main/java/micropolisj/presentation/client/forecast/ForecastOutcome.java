package micropolisj.presentation.client.forecast;

import java.util.List;
import java.util.function.ToIntFunction;
import micropolisj.gameplay.tool.ToolResult;

/**
 * What a forecast found: how the city with the tool differs from the city without it.
 *
 * @param result what came of the tool; unless it is {@link ToolResult#SUCCESS}, the tool was not
 *     applied and no value differs
 * @param unpoweredZones the difference in zones without power
 * @param around the differences of the averages near the place of the tool
 * @param city the differences of the averages of the whole city
 */
public record ForecastOutcome(
    ToolResult result,
    Difference population,
    Difference funds,
    Difference unpoweredZones,
    Averages around,
    Averages city) {

  static ForecastOutcome notApplied(ToolResult result) {
    return new ForecastOutcome(
        result, Difference.NONE, Difference.NONE, Difference.NONE, Averages.NONE, Averages.NONE);
  }

  /** The outcome that the pairs of copies agree on. */
  static ForecastOutcome from(List<Trial> trials) {
    ToolResult result = trials.getFirst().result();
    if (result != ToolResult.SUCCESS) {
      return notApplied(result);
    }
    List<Reading> changes = trials.stream().map(Trial::change).toList();
    return new ForecastOutcome(
        result,
        across(changes, Reading::population),
        across(changes, Reading::funds),
        across(changes, Reading::unpoweredZones),
        averages(changes.stream().map(Reading::around).toList()),
        averages(changes.stream().map(Reading::city).toList()));
  }

  private static Averages averages(List<Levels> changes) {
    return new Averages(
        across(changes, Levels::landValue),
        across(changes, Levels::crime),
        across(changes, Levels::pollution));
  }

  private static <T> Difference across(List<T> changes, ToIntFunction<T> value) {
    return Difference.among(changes.stream().mapToInt(value).toArray());
  }
}
