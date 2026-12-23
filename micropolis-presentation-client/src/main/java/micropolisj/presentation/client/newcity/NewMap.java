package micropolisj.presentation.client.newcity;

import java.util.Locale;
import java.util.function.IntConsumer;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.generation.TerrainShares;

/**
 * A map the player may choose, its shares of water and forest, and what starts to play it at the
 * given difficulty.
 */
public record NewMap(MapSource map, TerrainShares shares, IntConsumer play) {

  /**
   * The name of the city on this map in the language of {@code locale}; the same map always has the
   * same name.
   */
  public String name(Locale locale) {
    return CityNames.forMap(map.tiles(), locale);
  }
}
