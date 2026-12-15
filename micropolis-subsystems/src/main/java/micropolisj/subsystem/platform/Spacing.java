package micropolisj.subsystem.platform;

import com.formdev.flatlaf.util.UIScale;
import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/** The fixed distances and sizes of the controls around the map, given for 100 %. */
public final class Spacing {

  private Spacing() {}

  /** A distance in pixels, enlarged with the interface. */
  public static int length(int pixels) {
    return UIScale.scale(pixels);
  }

  /** Insets, enlarged with the interface. */
  public static Insets insets(int top, int left, int bottom, int right) {
    return UIScale.scale(new Insets(top, left, bottom, right));
  }

  /** An empty border, enlarged with the interface. */
  public static Border border(int top, int left, int bottom, int right) {
    return new EmptyBorder(insets(top, left, bottom, right));
  }

  /** A fixed size, enlarged with the interface. */
  public static Dimension size(int width, int height) {
    return UIScale.scale(new Dimension(width, height));
  }
}
