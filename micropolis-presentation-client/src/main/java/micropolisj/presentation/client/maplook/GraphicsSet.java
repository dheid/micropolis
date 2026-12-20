package micropolisj.presentation.client.maplook;

import java.util.List;

/**
 * Where the pictures of the maps and the tool icons come from: a folder below {@code
 * /game-images/}, the classic set having none. A set need not hold every picture, because the
 * classic one stands in for each it lacks.
 */
public record GraphicsSet(String folder) {
  private static final GraphicsSet CLASSIC = new GraphicsSet("");
  private static final GraphicsSet MODERN = new GraphicsSet("modern");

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
    String classic = "/game-images/" + kind + "/" + file;
    if (folder.isEmpty()) {
      return List.of(classic);
    }
    return List.of("/game-images/" + folder + "/" + kind + "/" + file, classic);
  }
}
