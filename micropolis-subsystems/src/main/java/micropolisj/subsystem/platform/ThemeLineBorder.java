package micropolisj.subsystem.platform;

import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/**
 * A hairline frame of FlatLaf in the border color of the theme, which it reads again for every
 * painting, so that a theme switched at runtime reaches it.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class ThemeLineBorder extends AbstractBorder {
  private static final long serialVersionUID = 1L;

  private final int padding;
  private final int arc;

  /** Square, directly around its content. */
  public static ThemeLineBorder hairline() {
    return new ThemeLineBorder(1, 0);
  }

  /** With slightly rounded corners and room between the line and a preview. */
  public static ThemeLineBorder rounded() {
    return new ThemeLineBorder(4, 8);
  }

  @Override
  public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
    new FlatLineBorder(
            Spacing.insets(0, 0, 0, 0), UIManager.getColor("Component.borderColor"), 1, arc)
        .paintBorder(c, g, x, y, width, height);
  }

  @Override
  public Insets getBorderInsets(Component c, Insets insets) {
    Insets room = Spacing.insets(padding, padding, padding, padding);
    insets.set(room.top, room.left, room.bottom, room.right);
    return insets;
  }
}
