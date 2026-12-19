package micropolisj.presentation.client.query;

/**
 * One of the levels a query finds at a place, such as its crime.
 *
 * @param label what the level is about, for example "Crime"
 * @param value the level in words, for example "Dangerous"
 * @param step the level from 1 to {@link #STEPS}, for a meter beside the words
 * @param worseWhenHigher whether a higher level is bad news, as crime and pollution are
 */
public record ZoneLevel(String label, String value, int step, boolean worseWhenHigher) {
  /** The number of levels each measure has. */
  public static final int STEPS = 4;
}
