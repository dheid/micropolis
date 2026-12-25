package micropolisj.presentation.client.newcity;

import com.google.common.base.Splitter;
import java.text.MessageFormat;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.ResourceBundle;
import java.util.random.RandomGenerator;
import micropolisj.foundation.map.TileView;

/**
 * Names the city of a generated map after its landscape, from the parts of names in the {@code
 * CityNames} bundle. The name follows from the terrain and the language alone, so that a map keeps
 * its name while the player browses, and the random numbers of the simulation stay as they are.
 */
public final class CityNames {
  private static final String BUNDLE = "strings.CityNames";
  private static final Splitter PARTS = Splitter.on(',').trimResults();
  private static final int HASH_FACTOR = 31;

  private CityNames() {}

  /** The name of the city on this map in the language of the locale. */
  public static String forMap(TileView tiles, Locale locale) {
    ResourceBundle parts = ResourceBundle.getBundle(BUNDLE, locale);
    String landscape = Landscape.ofTiles(tiles).name().toLowerCase(Locale.ROOT);
    RandomGenerator choice = new Random(hash(tiles));
    String start = pick(parts.getString(landscape + ".start"), choice);
    String end = pick(parts.getString(landscape + ".end"), choice);
    return MessageFormat.format(parts.getString("pattern"), start, end);
  }

  private static String pick(String list, RandomGenerator choice) {
    List<String> parts = PARTS.splitToList(list);
    return parts.get(choice.nextInt(parts.size()));
  }

  private static int hash(TileView tiles) {
    int hash = 0;
    for (int y = 0; y < tiles.getHeight(); y++) {
      for (int x = 0; x < tiles.getWidth(); x++) {
        hash = HASH_FACTOR * hash + tiles.getTile(x, y);
      }
    }
    return hash;
  }
}
