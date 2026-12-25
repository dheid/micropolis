package micropolisj.presentation.client.evaluation;

/**
 * A chosen measure as a front end shows it.
 *
 * @param value the value of the latest evaluation, written for the player
 */
public record MeasureRow(CityMeasure measure, String value, Trend trend) {
  /** Where the value itself went: 1 up, -1 down, 0 nowhere or not known. */
  public int direction() {
    int gain =
        switch (trend) {
          case BETTER -> 1;
          case WORSE -> -1;
          case UNCHANGED, UNKNOWN -> 0;
        };
    return measure.isHigherBetter() ? gain : -gain;
  }
}
