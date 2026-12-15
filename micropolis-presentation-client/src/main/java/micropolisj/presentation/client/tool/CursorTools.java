package micropolisj.presentation.client.tool;

/**
 * What the keyboard asks of the selected tool at the tile the cursor names. The keys mirror the
 * mouse: showing where the tool would be used, beginning a stroke, drawing it on and applying it.
 */
public interface CursorTools {

  /** Shows where the tool would be used, without using it. */
  void showAt(int x, int y);

  /** Begins to use the tool at this tile; the query tool answers at once instead. */
  void beginAt(int x, int y);

  /** Draws the stroke being used on to this tile. */
  void drawTo(int x, int y);

  /** Applies what has been drawn. */
  void finishDrawing();

  /** Whether a stroke is being drawn. */
  boolean isDrawing();
}
