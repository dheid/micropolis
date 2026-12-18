package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.UIManager;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.gameplay.City;
import micropolisj.subsystem.platform.InterfaceLook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The panes follow a theme that is switched while they are shown. */
class ThemedPanesTest {

  @AfterEach
  void restoreTheDefaultTheme() {
    InterfaceLook.apply(InterfaceTheme.LIGHT);
  }

  @Test
  void graphIsDrawnOnTheBackgroundOfTheTheme() {
    City city = new City(new Random(3));
    GraphArea graph = new GraphArea(city::getHistory, () -> false, Map.of());
    graph.setSize(300, 100);
    new JPanel().add(graph); // the bevel border takes its shades from the parent
    graph.setSize(300, 100);
    BufferedImage image = new BufferedImage(300, 100, BufferedImage.TYPE_INT_RGB);
    InterfaceLook.apply(InterfaceTheme.DARK);

    Graphics2D g = image.createGraphics();
    g.setClip(0, 0, 300, 100);
    graph.printAll(g);
    g.dispose();

    assertThat(new Color(image.getRGB(150, 5)))
        .isEqualTo(UIManager.getColor("Micropolis.graph.background"));
  }
}
