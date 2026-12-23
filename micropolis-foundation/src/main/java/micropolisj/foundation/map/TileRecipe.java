package micropolisj.foundation.map;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * The definition of all tiles ({@code tiles.rc}): the simulation reads the behavior from it, front
 * ends the images.
 */
public final class TileRecipe {
  private static final String RESOURCE = "/graphics/tiles.rc";
  private static final String DRAWN_ONLY = "/graphics/drawn_tiles.rc";

  private TileRecipe() {}

  /** Reads the recipe; every call returns a fresh copy. */
  public static Properties load() {
    Properties recipe = new Properties();
    read(RESOURCE, recipe);
    return recipe;
  }

  /**
   * Reads the recipe and the tiles that only maps draw ({@code drawn_tiles.rc}). The simulation
   * does not know those, so a city file cannot bring them into a city.
   */
  static Properties loadWithDrawnTiles() {
    Properties recipe = load();
    read(DRAWN_ONLY, recipe);
    return recipe;
  }

  private static void read(String resource, Properties recipe) {
    try (Reader reader =
        new InputStreamReader(
            checkNotNull(TileRecipe.class.getResourceAsStream(resource), resource),
            StandardCharsets.UTF_8)) {
      recipe.load(reader);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + resource, e);
    }
  }
}
