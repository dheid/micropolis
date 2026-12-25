package micropolisj.presentation.client.evaluation;

import java.util.Arrays;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.LocalizedNumbers;

/** The chosen measures of one city and the choice of them, for a front end to draw. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class MeasureSection {
  private final ChosenMeasures chosen;
  private final MeasureBoard board;

  /** Follows the city from now on, whether or not anything draws it. */
  public static MeasureSection forCity(ChosenMeasures chosen, MeasuredCity city) {
    YearlyValues values = YearlyValues.follow(city);
    return new MeasureSection(chosen, new MeasureBoard(chosen, values, city.events()));
  }

  /** The chosen measures in the order chosen. */
  public List<MeasureRow> rows() {
    return board.standings().stream()
        .map(standing ->
            new MeasureRow(
                standing.measure(),
                written(standing.measure(), standing.value()),
                standing.trend()))
        .toList();
  }

  private static String written(CityMeasure measure, int value) {
    return measure == CityMeasure.FUNDS ? GameFormats.funds(value) : LocalizedNumbers.number(value);
  }

  /** Every measure there is to choose. */
  public List<MeasureChoice> choices() {
    List<CityMeasure> wanted = chosen.get();
    return Arrays.stream(CityMeasure.values())
        .map(measure -> new MeasureChoice(measure, wanted.contains(measure)))
        .toList();
  }

  /**
   * Chooses a measure or takes it back.
   *
   * @return whether that was done; a fourth measure is refused
   */
  public boolean choose(CityMeasure measure, boolean wanted) {
    if (wanted) {
      return chosen.choose(measure);
    }
    chosen.remove(measure);
    return true;
  }

  /** Has {@code listener} called whenever rows or choices may have changed; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    return board.subscribe(listener);
  }
}
