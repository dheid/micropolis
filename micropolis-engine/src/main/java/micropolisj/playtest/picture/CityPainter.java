package micropolisj.playtest.picture;

import java.io.IOException;
import micropolisj.engine.Micropolis;

/**
 * Draws pictures of a city. The engine has no graphics of its own, so the front end provides this
 * as a service.
 */
@FunctionalInterface
public interface CityPainter {

  /** The picture as a PNG file. Painting never changes the city. */
  byte[] paint(Micropolis city, PictureRequest request) throws IOException;
}
