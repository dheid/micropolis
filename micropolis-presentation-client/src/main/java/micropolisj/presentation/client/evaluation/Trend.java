package micropolisj.presentation.client.evaluation;

/** How a measure has moved since last year, seen from what the player wants of it. */
public enum Trend {
  BETTER,
  WORSE,
  UNCHANGED,
  /** No year has passed yet. */
  UNKNOWN;

  static Trend between(CityMeasure measure, int lastYear, int now) {
    int gain = Integer.signum(Integer.compare(now, lastYear)) * (measure.isHigherBetter() ? 1 : -1);
    if (gain == 0) {
      return UNCHANGED;
    }
    return gain > 0 ? BETTER : WORSE;
  }
}
