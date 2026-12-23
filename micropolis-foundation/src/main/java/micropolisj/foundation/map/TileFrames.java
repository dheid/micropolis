package micropolisj.foundation.map;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/**
 * Which cells of the tile sheets make up each tile, in drawing order. Every front end picks the
 * images of a tile through it, so that all draw the same picture.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class TileFrames {
  private static final TileFrames ALL = readAll();

  private final List<List<TileFrame>> layersByTile;
  private final int classicTiles;

  /**
   * The layers of all tiles from the recipe ({@link TileRecipe}), which is read only once, because
   * parsing it takes several milliseconds and every map asks for them.
   */
  public static TileFrames load() {
    return ALL;
  }

  private static TileFrames readAll() {
    Properties recipe = TileRecipe.loadWithDrawnTiles();
    @Nullable String[] tileNames = TileSpec.generateTileNames(recipe);
    List<TileFrame> dirt = readLayers(DIRT, checkNotNull(tileNames[DIRT]), recipe);
    List<List<TileFrame>> layersByTile = new ArrayList<>(tileNames.length);
    for (int tileNumber = 0; tileNumber < tileNames.length; tileNumber++) {
      String name = tileNames[tileNumber];
      List<TileFrame> layers = name == null ? List.of() : readLayers(tileNumber, name, recipe);
      // some tiles are defined without an image; the simulation can still create them
      layersByTile.add(layers.isEmpty() ? dirt : layers);
    }
    return new TileFrames(List.copyOf(layersByTile), countClassicTiles(tileNames));
  }

  /** One past the highest tile that the classic layout can hold. */
  private static int countClassicTiles(@Nullable String... tileNames) {
    int number = Math.min(tileNames.length, LOMASK + 1);
    while (tileNames[number - 1] == null) {
      number--;
    }
    return number;
  }

  private static List<TileFrame> readLayers(int tileNumber, String tileName, Properties recipe) {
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

  /**
   * The number of the tile a map cell shows, without the flags. A number that the classic layout
   * can hold wraps around the classic tiles; one above it need not have a tile.
   */
  public int tileNumber(int cell) {
    int number = cell & NUMBER_MASK;
    return number <= LOMASK ? number % classicTiles : number;
  }

  /**
   * The layers of the tile at a map cell in drawing order, the bottom layer first; those of dirt
   * for a number without a tile.
   */
  public List<TileFrame> layersOf(int cell) {
    int number = tileNumber(cell);
    return layersByTile.get(number < layersByTile.size() ? number : DIRT);
  }
}
