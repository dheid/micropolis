package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.Component;
import java.awt.Cursor;
import javax.swing.JComponent;
import javax.swing.JSplitPane;
import javax.swing.plaf.basic.BasicSplitPaneUI;

/** The arrows on the divider of a folding pane, which say what they do, also to screen readers. */
final class FoldArrows {

  private FoldArrows() {}

  /** Explains the arrows of the divider and names them after the part they fold. */
  static void explain(JSplitPane pane) {
    if (pane.getUI() instanceof BasicSplitPaneUI split && split.getDivider() != null) {
      for (Component arrow : split.getDivider().getComponents()) {
        if (arrow instanceof JComponent button) {
          button.setToolTipText(STRINGS.getString("fold.tip"));
          button
              .getAccessibleContext()
              .setAccessibleName(pane.getAccessibleContext().getAccessibleName());
        }
      }
    }
  }

  /** Keeps the arrow cursor on the divider, which does not resize the part. */
  static void keepArrowCursor(JSplitPane pane) {
    if (pane.getUI() instanceof BasicSplitPaneUI split && split.getDivider() != null) {
      split.getDivider().setCursor(Cursor.getDefaultCursor());
    }
  }
}
