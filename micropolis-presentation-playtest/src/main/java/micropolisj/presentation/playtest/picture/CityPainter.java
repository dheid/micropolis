package micropolisj.presentation.playtest.picture;

import java.io.IOException;
import micropolisj.gameplay.City;

/**
 * Draws pictures of a city. The engine has no graphics of its own, so the front end provides this
 * as a service.
 */
@FunctionalInterface
public interface CityPainter {

  /** The picture as a PNG file. Painting never changes the city. */
  byte[] paint(City city, PictureRequest request) throws IOException;
}
