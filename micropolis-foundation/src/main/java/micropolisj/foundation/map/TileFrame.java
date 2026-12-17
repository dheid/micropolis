package micropolisj.foundation.map;

import com.google.common.base.Splitter;
import java.util.List;

/**
 * One image layer of a tile: the tile sheet {@code image} (without extension) and the position of
 * the 16-pixel cell within it.
 */
public record TileFrame(String image, int offsetX, int offsetY) {

  /** Reads a layer written as {@code name} or {@code name@x} or {@code name@x,y}. */
  public static TileFrame parse(String layer) {
    int at = layer.indexOf('@');
    if (at < 0) {
      return new TileFrame(layer, 0, 0);
    }
    List<String> offsets = Splitter.on(',').splitToList(layer.substring(at + 1));
    int offsetY = offsets.size() > 1 ? Integer.parseInt(offsets.get(1)) : 0;
    return new TileFrame(layer.substring(0, at), Integer.parseInt(offsets.get(0)), offsetY);
  }
}
