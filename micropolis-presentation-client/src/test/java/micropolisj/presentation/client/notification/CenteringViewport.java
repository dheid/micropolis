package micropolisj.presentation.client.notification;

import lombok.Getter;
import micropolisj.presentation.client.minimap.MiniMapViewport;
import micropolisj.presentation.client.minimap.ViewFrame;

/** A main map that only remembers where it was last centered. */
final class CenteringViewport implements MiniMapViewport {
  @Getter private String center = "";

  @Override
  public ViewFrame frame() {
    return new ViewFrame(0, 0, 1, 1);
  }

  @Override
  public void centerOn(double tileX, double tileY) {
    center = tileX + "," + tileY;
  }

  @Override
  public void pan(int directionX, int directionY, boolean wholeScreen) {
    // the tests never pan
  }

  @Override
  public Runnable subscribe(Runnable changed) {
    return () -> {};
  }
}
