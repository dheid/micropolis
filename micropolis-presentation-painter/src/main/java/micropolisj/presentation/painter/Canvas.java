package micropolisj.presentation.painter;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

/** Paints components that are in no window. */
final class Canvas {

  private Canvas() {}

  /** The whole component at the given size. */
  static BufferedImage paint(JComponent component, Dimension size) {
    component.setSize(size);
    layOut(component);
    BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    graphics.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    graphics.setClip(0, 0, size.width, size.height);
    component.print(graphics);
    graphics.dispose();
    return image;
  }

  /** Without a window nothing lays out the children by itself. */
  private static void layOut(Component component) {
    component.doLayout();
    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        layOut(child);
      }
    }
  }
}
