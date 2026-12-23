package micropolisj.presentation.client.minimap;

/** The main map as the small map sees it: it reads which part is shown and moves it. */
public interface MiniMapViewport {

  /** The part of the city that is shown. */
  ViewFrame frame();

  /** Puts the given place, in tiles, in the middle, as far as the edges of the city allow. */
  void centerOn(double tileX, double tileY);

  /**
   * Like {@link #centerOn}, for a place that the game shows, such as that of a message or the
   * middle of another city: not a move of the player.
   */
  default void showPlace(double tileX, double tileY) {
    centerOn(tileX, tileY);
  }

  /**
   * Moves the view by one step in a direction ({@code -1}, {@code 0} or {@code 1} for each axis),
   * or by a whole screen.
   */
  void pan(int directionX, int directionY, boolean wholeScreen);

  /** Calls the listener whenever the shown part changes; the result stops that. */
  Runnable subscribe(Runnable changed);
}
