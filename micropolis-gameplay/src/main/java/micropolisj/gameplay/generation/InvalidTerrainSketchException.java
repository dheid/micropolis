package micropolisj.gameplay.generation;

/** A terrain sketch that does not have the expected size or holds an unknown character. */
public final class InvalidTerrainSketchException extends Exception {
  private static final long serialVersionUID = 1L;

  InvalidTerrainSketchException(int line, int column, String problem) {
    super("line " + line + ", column " + column + ": " + problem);
  }
}
