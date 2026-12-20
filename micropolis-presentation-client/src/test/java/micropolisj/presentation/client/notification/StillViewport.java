package micropolisj.presentation.client.notification;

import micropolisj.presentation.client.minimap.MiniMapViewport;
import micropolisj.presentation.client.minimap.ViewFrame;

/** A main map that never moves. */
final class StillViewport implements MiniMapViewport {
  @Override
  public ViewFrame frame() {
    return new ViewFrame(0, 0, 1, 1);
  }

  @Override
  public void centerOn(double tileX, double tileY) {
    // the map stays where it is
  }

  @Override
  public void pan(int directionX, int directionY, boolean wholeScreen) {
    // the map stays where it is
  }

  @Override
  public Runnable subscribe(Runnable changed) {
    return () -> {};
  }
}
