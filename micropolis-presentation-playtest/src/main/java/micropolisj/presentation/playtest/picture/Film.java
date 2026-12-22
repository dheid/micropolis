package micropolisj.presentation.playtest.picture;

import java.util.function.Consumer;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;

/** A running film of a city, to be closed when it is done. */
public interface Film extends AutoCloseable {

  /**
   * The city was animated once. Hands every frame of the time this animation takes to {@code
   * frames}: the pixels row by row, four bytes each in the order blue, green, red and alpha.
   */
  void animated(Consumer<byte[]> frames);

  /** A tool was used on the tiles of the area. */
  void built(MicropolisTool tool, CityRect area);

  @Override
  void close();
}
