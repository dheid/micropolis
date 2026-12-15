package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.Icon;
import micropolisj.subsystem.platform.Snapshot;
import org.junit.jupiter.api.Test;

/** The unselected tools show their picture on a flat color, not on a checkerboard. */
class ToolPaletteIconsTest {

  @Test
  void showsNoCheckerboardBehindTheUnselectedTools() {
    ToolPalette palette = new ToolPalette(tool -> {});
    List<AbstractButton> buttons = Snapshot.parts(palette, AbstractButton.class).toList();

    int squares = buttons.stream().mapToInt(button -> alternatingSquares(button.getIcon())).sum();

    assertThat(squares).isZero();
  }

  private static int alternatingSquares(Icon icon) {
    BufferedImage image =
        new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
    icon.paintIcon(null, image.getGraphics(), 0, 0);
    return IconPixels.alternatingSquares(image);
  }
}
