package micropolisj.subsystem.render;

import java.awt.Dimension;
import java.awt.Point;
import javax.swing.JViewport;

/** Moves the visible part of a scrolled view. */
public final class ViewCentering {
  private ViewCentering() {}

  /**
   * Puts the given point of the view in the middle of the viewport, as far as the edges of the view
   * allow.
   */
  public static void centerOn(JViewport viewport, int x, int y) {
    Dimension extent = viewport.getExtentSize();
    Dimension viewSize = viewport.getViewSize();
    viewport.setViewPosition(
        new Point(
            Math.max(0, Math.min(x - extent.width / 2, viewSize.width - extent.width)),
            Math.max(0, Math.min(y - extent.height / 2, viewSize.height - extent.height))));
  }
}
