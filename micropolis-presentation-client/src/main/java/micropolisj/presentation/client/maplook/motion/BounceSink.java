package micropolisj.presentation.client.maplook.motion;

/** Receives the live bounces of a {@link BuildFeedback}, so that a front end can draw them. */
@FunctionalInterface
public interface BounceSink {

  /** One bounce: the tiles of the area and the scale to draw them at, around the middle of it. */
  void bounce(int x, int y, int width, int height, float scale);
}
