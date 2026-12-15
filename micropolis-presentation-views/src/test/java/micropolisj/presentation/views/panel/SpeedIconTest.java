package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.stream.IntStream;
import javax.swing.JLabel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SpeedIconTest {

  private static int[] pixels(int chevrons) {
    SpeedIcon icon = new SpeedIcon(chevrons);
    BufferedImage picture =
        new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
    JLabel owner = new JLabel();
    owner.setForeground(Color.RED);
    Graphics2D graphics = picture.createGraphics();
    icon.paintIcon(owner, graphics, 0, 0);
    graphics.dispose();
    return picture.getRGB(
        0, 0, picture.getWidth(), picture.getHeight(), null, 0, picture.getWidth());
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 2, 3, 4, 5})
  void drawsInTheColorOfTheButton(int chevrons) {
    assertThat(Arrays.stream(pixels(chevrons))).contains(Color.RED.getRGB());
  }

  @Test
  void showsAnotherPictureForEverySpeed() {
    assertThat(IntStream.rangeClosed(0, 5).mapToObj(steps -> Arrays.toString(pixels(steps))))
        .doesNotHaveDuplicates();
  }
}
