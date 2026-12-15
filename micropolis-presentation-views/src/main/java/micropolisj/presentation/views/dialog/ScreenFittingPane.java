package micropolisj.presentation.views.dialog;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JScrollPane;

/**
 * Keeps the content of a window within a given size: content that is larger, as with a large text
 * size on a small screen, scrolls instead of being cut off, also to whatever gets the focus.
 */
public final class ScreenFittingPane extends JScrollPane {
  private final Dimension maximum;

  public ScreenFittingPane(JComponent content, Dimension maximum) {
    super(content);
    this.maximum = new Dimension(maximum);
    setBorder(BorderFactory.createEmptyBorder());
    follow(
        content,
        new FocusAdapter() {
          @Override
          public void focusGained(FocusEvent event) {
            JComponent focused = (JComponent) event.getComponent();
            focused.scrollRectToVisible(
                new Rectangle(0, 0, focused.getWidth(), focused.getHeight()));
          }
        });
  }

  private static void follow(Container root, FocusListener listener) {
    for (Component child : root.getComponents()) {
      if (child instanceof JComponent component) {
        component.addFocusListener(listener);
        follow(component, listener);
      }
    }
  }

  @Override
  public Dimension getPreferredSize() {
    Dimension content = getViewport().getView().getPreferredSize();
    int width = content.width;
    int height = content.height;
    if (content.height > maximum.height) {
      width += getVerticalScrollBar().getPreferredSize().width;
    }
    if (content.width > maximum.width) {
      height += getHorizontalScrollBar().getPreferredSize().height;
    }
    return new Dimension(Math.min(width, maximum.width), Math.min(height, maximum.height));
  }
}
