package micropolisj.gui.platform;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import lombok.RequiredArgsConstructor;

/** A one pixel line in a color of the theme, which it reads again for every painting. */
@RequiredArgsConstructor
public final class ThemeLineBorder extends AbstractBorder {
  private static final long serialVersionUID = 1L;

  private final String colorKey;

  @Override
  public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
    Graphics line = g.create();
    line.setColor(UIManager.getColor(colorKey));
    line.drawRect(x, y, width - 1, height - 1);
    line.dispose();
  }

  @Override
  public Insets getBorderInsets(Component c, Insets insets) {
    insets.set(1, 1, 1, 1);
    return insets;
  }
}
