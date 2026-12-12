package micropolisj.gui.render;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import lombok.RequiredArgsConstructor;

/** Scrolls the surrounding scroll pane while the middle mouse button drags the view. */
@RequiredArgsConstructor
final class DragPanner extends MouseAdapter {
  private final JComponent view;
  private int dragX;
  private int dragY;
  private boolean dragging;

  @Override
  public void mousePressed(MouseEvent e) {
    if (e.getButton() == MouseEvent.BUTTON2) {
      dragging = true;
      dragX = e.getX();
      dragY = e.getY();
    }
  }

  @Override
  public void mouseReleased(MouseEvent e) {
    if (e.getButton() == MouseEvent.BUTTON2) {
      dragging = false;
    }
  }

  @Override
  public void mouseDragged(MouseEvent e) {
    if (dragging) {
      JScrollPane js = (JScrollPane) view.getParent().getParent();
      js.getHorizontalScrollBar()
          .setValue(js.getHorizontalScrollBar().getValue() - (e.getX() - dragX));
      js.getVerticalScrollBar().setValue(js.getVerticalScrollBar().getValue() - (e.getY() - dragY));
    }
  }
}
