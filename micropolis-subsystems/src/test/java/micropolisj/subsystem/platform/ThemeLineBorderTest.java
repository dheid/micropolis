package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.UIManager;
import org.junit.jupiter.api.Test;

class ThemeLineBorderTest {
  private static final int SIZE = 20;

  @Test
  void roundedBorderLeavesMoreRoomThanTheHairline() {
    Insets hairline = ThemeLineBorder.hairline().getBorderInsets(new JPanel());
    Insets rounded = ThemeLineBorder.rounded().getBorderInsets(new JPanel());

    assertThat(rounded.left).isGreaterThan(hairline.left);
  }

  @Test
  void paintsTheLineInTheBorderColorOfTheTheme() {
    Color before = UIManager.getColor("Component.borderColor");
    UIManager.put("Component.borderColor", Color.RED);
    try {
      BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
      Graphics2D graphics = image.createGraphics();
      ThemeLineBorder.hairline().paintBorder(new JPanel(), graphics, 0, 0, SIZE, SIZE);
      graphics.dispose();

      assertThat(image.getRGB(0, SIZE / 2)).isEqualTo(Color.RED.getRGB());
    } finally {
      UIManager.put("Component.borderColor", before);
    }
  }
}
