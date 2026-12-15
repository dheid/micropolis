package micropolisj.presentation.views.panel;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.io.Serializable;
import javax.swing.Icon;
import micropolisj.subsystem.platform.Spacing;

/**
 * The picture of a speed: the two bars of a pause, or one chevron for every step of speed. It takes
 * the color of the button, so that it stays readable with every theme.
 */
record SpeedIcon(int chevrons) implements Icon, Serializable {

  // sizes at 100 %
  private static final int WIDTH = 22;
  private static final int HEIGHT = 12;
  private static final int CHEVRON_WIDTH = 4;
  private static final int CHEVRON_STEP = 4;

  @Override
  public int getIconWidth() {
    return Spacing.length(WIDTH);
  }

  @Override
  public int getIconHeight() {
    return Spacing.length(HEIGHT);
  }

  @Override
  public void paintIcon(Component component, Graphics graphics, int x, int y) {
    Graphics2D picture = (Graphics2D) graphics.create();
    try {
      picture.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      picture.translate(x, y);
      picture.scale((double) getIconWidth() / WIDTH, (double) getIconHeight() / HEIGHT);
      picture.setColor(component.getForeground());
      if (chevrons == 0) {
        picture.fillRect(6, 0, 4, HEIGHT);
        picture.fillRect(13, 0, 4, HEIGHT);
      } else {
        paintChevrons(picture);
      }
    } finally {
      picture.dispose();
    }
  }

  private void paintChevrons(Graphics2D picture) {
    picture.setStroke(new BasicStroke(1.5f));
    int width = (chevrons - 1) * CHEVRON_STEP + CHEVRON_WIDTH;
    float left = (WIDTH - width) / 2.0f;
    Path2D chevron = new Path2D.Float();
    for (int i = 0; i < chevrons; i++) {
      float start = left + i * CHEVRON_STEP;
      chevron.reset();
      chevron.moveTo(start, 1);
      chevron.lineTo(start + CHEVRON_WIDTH, HEIGHT / 2.0);
      chevron.lineTo(start, HEIGHT - 1);
      picture.draw(chevron);
    }
  }
}
