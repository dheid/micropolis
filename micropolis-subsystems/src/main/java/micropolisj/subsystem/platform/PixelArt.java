package micropolisj.subsystem.platform;

import com.formdev.flatlaf.util.UIScale;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/**
 * Pictures with their own pixel size, enlarged with the interface like {@link Spacing}. The pixels
 * are repeated, never blended, so that the art stays sharp.
 */
public final class PixelArt {

  private PixelArt() {}

  /** A copy of the graphics that takes the pixels of the art; dispose of it after painting. */
  public static Graphics2D graphics(Graphics g) {
    return graphics(g, UIScale.getZoomFactor());
  }

  /**
   * A copy of the graphics that takes the pixels of the art at another scale than the interface;
   * dispose of it after painting.
   */
  public static Graphics2D graphics(Graphics g, double scale) {
    Graphics2D copy = (Graphics2D) g.create();
    copy.setRenderingHint(
        RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    copy.scale(scale, scale);
    return copy;
  }

  /** The icon, enlarged with the interface. */
  public static Icon icon(Icon icon) {
    return new Icon() {
      @Override
      public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D copy = (Graphics2D) g.create();
        copy.translate(x, y);
        Graphics2D art = graphics(copy);
        icon.paintIcon(c, art, 0, 0);
        art.dispose();
        copy.dispose();
      }

      @Override
      public int getIconWidth() {
        return Spacing.length(icon.getIconWidth());
      }

      @Override
      public int getIconHeight() {
        return Spacing.length(icon.getIconHeight());
      }
    };
  }
}
