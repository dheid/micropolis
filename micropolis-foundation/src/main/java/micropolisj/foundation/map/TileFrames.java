package micropolisj.foundation.map;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.LOMASK;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/**
 * Which cells of the tile sheets make up each tile, in drawing order. Every front end picks the
 * images of a tile through it, so that all draw the same picture.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class TileFrames {
  private static final TileFrames ALL = readAll();

  private final List<List<TileFrame>> layersByTile;

  /**
   * The layers of all tiles from the recipe ({@link TileRecipe}), which is read only once, because
   * parsing it takes several milliseconds and every map asks for them.
   */
  public static TileFrames load() {
    return ALL;
  }

  private static TileFrames readAll() {
    Properties recipe = TileRecipe.load();
    String[] tileNames = TileSpec.generateTileNames(recipe);
    List<TileFrame> dirt = readLayers(DIRT, tileNames, recipe);
    List<List<TileFrame>> layersByTile = new ArrayList<>(tileNames.length);
    for (int tileNumber = 0; tileNumber < tileNames.length; tileNumber++) {
      List<TileFrame> layers = readLayers(tileNumber, tileNames, recipe);
      // some tiles are defined without an image; the simulation can still create them
      layersByTile.add(layers.isEmpty() ? dirt : layers);
    }
    return new TileFrames(List.copyOf(layersByTile));
  }

  private static List<TileFrame> readLayers(int tileNumber, String[] tileNames, Properties recipe) {
    String tileName = tileNames[tileNumber];
    TileSpec spec =
        TileSpec.parse(tileNumber, tileName, checkNotNull(recipe.getProperty(tileName)), recipe);
    List<TileFrame> layers = new ArrayList<>();
    for (String layer : spec.getImages()) {
      layers.add(TileFrame.parse(layer));
    }
    return List.copyOf(layers);
  }

  public int getTileCount() {
    return layersByTile.size();
  }

  /** The number of the tile a map cell shows: its low bits, without the flags. */
  public int tileNumber(int cell) {
    return (cell & LOMASK) % layersByTile.size();
  }

  /** The layers of the tile at a map cell in drawing order, the bottom layer first. */
  public List<TileFrame> layersOf(int cell) {
    return layersByTile.get(tileNumber(cell));
  }
}
