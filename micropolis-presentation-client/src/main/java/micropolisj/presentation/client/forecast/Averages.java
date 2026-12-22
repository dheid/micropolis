package micropolisj.presentation.client.forecast;

/** The differences of the averages of an area. */
public record Averages(Difference landValue, Difference crime, Difference pollution) {

  static final Averages NONE = new Averages(Difference.NONE, Difference.NONE, Difference.NONE);
}
