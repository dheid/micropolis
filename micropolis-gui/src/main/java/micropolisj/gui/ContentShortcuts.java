package micropolisj.gui;

import static micropolisj.gui.text.GuiStrings.STRINGS;

import com.google.common.base.Splitter;
import java.awt.event.ActionEvent;
import java.util.function.IntConsumer;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/** The keys of the main window that have no menu item of their own. */
final class ContentShortcuts {

  private ContentShortcuts() {}

  static void bind(JComponent content, IntConsumer zoom, Runnable escape) {
    bind(content, "main.zoom_in", () -> zoom.accept(1));
    bind(content, "main.zoom_out", () -> zoom.accept(-1));
    bind(content, "main.escape", escape);
  }

  private static void bind(JComponent content, String name, Runnable body) {
    for (String stroke :
        Splitter.on(',').trimResults().split(STRINGS.getString(name + ".shortcut"))) {
      content
          .getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
          .put(KeyStroke.getKeyStroke(stroke), name);
    }
    content
        .getActionMap()
        .put(
            name,
            new AbstractAction() {
              private static final long serialVersionUID = 1L;

              @Override
              public void actionPerformed(ActionEvent e) {
                body.run();
              }
            });
  }
}
