package micropolisj.testing;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.JComponent;
import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;

/** A powered city and a way to see whether a component draws it, without a display. */
public final class HeadlessRendering {
  private HeadlessRendering() {}

  public static City city() {
    City city = new City(new Random(7));
    city.getBudget().setTotalFunds(1_000_000);
    MicropolisTool.POWERPLANT.beginStroke(city.getToolTarget(), 20, 24).apply();
    MicropolisTool.RESIDENTIAL.beginStroke(city.getToolTarget(), 30, 24).apply();
    for (int i = 0; i < 300; i++) {
      city.getSimulation().step().animate();
    }
    return city;
  }

  /** Whether the component paints anything at its preferred size. */
  public static boolean paintsContent(JComponent component) {
    Dimension size = component.getPreferredSize();
    if (size.width <= 0 || size.height <= 0) {
      size = new Dimension(200, 200);
    }
    component.setSize(size);
    component.doLayout();
    BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    component.printAll(g);
    g.dispose();
    return hasContent(image);
  }

  private static boolean hasContent(BufferedImage image) {
    for (int y = 0; y < image.getHeight(); y += 3) {
      for (int x = 0; x < image.getWidth(); x += 3) {
        if ((image.getRGB(x, y) >>> 24) != 0) {
          return true;
        }
      }
    }
    return false;
  }
}
