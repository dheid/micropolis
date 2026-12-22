package micropolisj.presentation.client.maplook;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.List;

/**
 * Where the pictures of the maps and the tool icons come from: a folder below {@code
 * /game-images/}, the classic set having none. A set need not hold every picture, because the
 * classic one stands in for each it lacks. All pictures of its own have {@code tileSize} pixels for
 * the edge of a tile, 16 as the classic ones or 32; sprites count as tiles do.
 */
public record GraphicsSet(String folder, int tileSize) {
  /** The edge of a tile in the pictures of the original game, in pixels. */
  public static final int CLASSIC_TILE = 16;

  private static final int FINE_TILE = 32;
  private static final String ROOT = "/game-images/";
  private static final GraphicsSet CLASSIC = new GraphicsSet("", CLASSIC_TILE);
  private static final GraphicsSet MODERN = new GraphicsSet("modern", CLASSIC_TILE);

  /** Checks the tile size, because the map can only draw these two. */
  public GraphicsSet {
    checkArgument(
        tileSize == CLASSIC_TILE || tileSize == FINE_TILE, "Tiles of %s pixels", tileSize);
  }

  /** The pictures of the original game. */
  public static GraphicsSet classic() {
    return CLASSIC;
  }

  /** The pictures of the modern mode. */
  public static GraphicsSet modern() {
    return MODERN;
  }

  /**
   * The resources that may hold the picture {@code file} of the {@code kind}, for example {@code
   * tiles}, the preferred one first.
   */
  public List<String> candidates(String kind, String file) {
    String classic = ROOT + kind + "/" + file;
    if (folder.isEmpty()) {
      return List.of(classic);
    }
    return List.of(ownPath() + kind + "/" + file, classic);
  }

  /** The edge of a tile in the picture at {@code resource}, one of the {@link #candidates}. */
  public int tileSizeOf(String resource) {
    return !folder.isEmpty() && resource.startsWith(ownPath()) ? tileSize : CLASSIC_TILE;
  }

  /**
   * Whether a picture of more pixels than the screen shows is averaged. The classic resolution
   * leaves pixels out instead, as the original look.
   */
  public boolean isAveraged() {
    return tileSize > CLASSIC_TILE;
  }

  private String ownPath() {
    return ROOT + folder + "/";
  }
}
