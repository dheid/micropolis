package micropolisj.presentation.client.maplook;

/** Receives the cars of a {@link TrafficFlow}. */
@FunctionalInterface
public interface CarSink {

  /** A car whose middle is at x and y in tiles of the map, driving towards {@code heading}. */
  void car(float x, float y, Heading heading, int argb);
}
