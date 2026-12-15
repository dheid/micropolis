package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import micropolisj.subsystem.platform.Spacing;

/**
 * For a display that can be clicked: it looks as before, apart from the hand cursor and the focus
 * ring, and is pressed with Space or Enter.
 */
final class DisplayButton {
  private static final String ACTIVATE = "display.activate";
  // see-through instead of no content area, without which the theme draws no focus ring
  private static final String STYLE =
      "borderWidth: 0; focusWidth: 2; innerFocusWidth: 0; background: #0000;"
          + " hoverBackground: #0000; pressedBackground: #0000";

  private DisplayButton() {}

  static void prepare(AbstractButton display, String tooltipKey) {
    display.putClientProperty(FlatClientProperties.STYLE, STYLE);
    // without the room a button keeps around its text, which would move the display
    display.setMargin(Spacing.insets(0, 0, 0, 0));
    display.setOpaque(false);
    // reached with Tab; a click leaves the focus with the map
    display.setRequestFocusEnabled(false);
    display.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    display.setToolTipText(STRINGS.getString(tooltipKey));
    display
        .getInputMap(JComponent.WHEN_FOCUSED)
        .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), ACTIVATE);
    display
        .getActionMap()
        .put(
            ACTIVATE,
            new AbstractAction() {
              private static final long serialVersionUID = 1L;

              @Override
              public void actionPerformed(ActionEvent e) {
                display.doClick();
              }
            });
  }
}
