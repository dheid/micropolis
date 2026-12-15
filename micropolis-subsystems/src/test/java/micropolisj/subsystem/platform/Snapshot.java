package micropolisj.subsystem.platform;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.stream.Stream;
import javax.swing.JComponent;

/** Draws components without a window and finds their parts. */
public final class Snapshot {

  private Snapshot() {}

  public static BufferedImage picture(JComponent component, Dimension size) {
    component.setSize(size);
    layOut(component);
    BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    component.printAll(g);
    g.dispose();
    return image;
  }

  public static int[] pixels(JComponent component) {
    BufferedImage image = picture(component, component.getPreferredSize());
    return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
  }

  /** The component itself and everything inside it, in the order of the tree. */
  public static <T extends Component> Stream<T> parts(Component root, Class<T> type) {
    Stream<T> self = type.isInstance(root) ? Stream.of(type.cast(root)) : Stream.empty();
    Stream<T> inside =
        root instanceof Container container
            ? Stream.of(container.getComponents()).flatMap(child -> parts(child, type))
            : Stream.empty();
    return Stream.concat(self, inside);
  }

  private static void layOut(Component component) {
    component.doLayout();
    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        layOut(child);
      }
    }
  }
}
