package micropolisj.presentation.views.input;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import com.google.common.base.Splitter;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import micropolisj.gameplay.setting.Speed;

/** The keys of the main window that have no menu item of their own. */
public final class ContentShortcuts {

  private ContentShortcuts() {}

  public static void bind(JComponent content, IntConsumer zoom, Runnable escape, Runnable pause) {
    bind(content, "main.zoom_in", () -> zoom.accept(1));
    bind(content, "main.zoom_out", () -> zoom.accept(-1));
    bind(content, "main.escape", escape);
    bind(content, "main.pause", pause);
  }

  private static void bind(JComponent content, String name, Runnable body) {
    bindWhen(content, JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT, name, body);
  }

  /** Binds the keys of the number pad that choose a speed, like the digits in the menu. */
  public static void bindSpeeds(JComponent content, Consumer<Speed> choose) {
    for (Speed speed : Speed.values()) {
      bind(content, "main.speed." + speed.name(), () -> choose.accept(speed));
    }
  }

  /**
   * Binds the keys that act only while the map has the focus. Tab then applies the tool instead of
   * moving the focus on, which Ctrl+Tab still does.
   */
  public static void bindMap(JComponent map, Runnable apply) {
    map.setFocusTraversalKeys(
        KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS,
        Set.of(KeyStroke.getKeyStroke(KeyEvent.VK_TAB, InputEvent.CTRL_DOWN_MASK)));
    bindWhen(map, JComponent.WHEN_FOCUSED, "main.apply_tool", apply);
  }

  /** Binds the keys that move the keyboard cursor on the map while it has the focus. */
  public static void bindCursor(JComponent map, MapCursor cursor) {
    bindCursorDirection(map, cursor, "left", -1, 0);
    bindCursorDirection(map, cursor, "right", 1, 0);
    bindCursorDirection(map, cursor, "up", 0, -1);
    bindCursorDirection(map, cursor, "down", 0, 1);
  }

  private static void bindCursorDirection(
      JComponent map, MapCursor cursor, String way, int dx, int dy) {
    bindWhen(map, JComponent.WHEN_FOCUSED, "main.cursor_" + way, () -> cursor.move(dx, dy));
    bindWhen(
        map,
        JComponent.WHEN_FOCUSED,
        "main.cursor_screen_" + way,
        () -> cursor.moveByScreen(dx, dy));
  }

  /** Binds the keys that move the view of the map while the given view has the focus. */
  public static void bindPan(JComponent map, JScrollPane scroll) {
    bindDirection(map, scroll.getHorizontalScrollBar(), "left", -1);
    bindDirection(map, scroll.getHorizontalScrollBar(), "right", 1);
    bindDirection(map, scroll.getVerticalScrollBar(), "up", -1);
    bindDirection(map, scroll.getVerticalScrollBar(), "down", 1);
  }

  // setting the value moves at once, so there is no animation that "reduce motion" would have to
  // stop
  private static void bindDirection(JComponent map, JScrollBar bar, String way, int sign) {
    bindWhen(
        map,
        JComponent.WHEN_FOCUSED,
        "main.pan_" + way,
        () -> bar.setValue(bar.getValue() + sign * bar.getUnitIncrement(sign)));
    bindWhen(
        map,
        JComponent.WHEN_FOCUSED,
        "main.pan_screen_" + way,
        () -> bar.setValue(bar.getValue() + sign * bar.getBlockIncrement(sign)));
  }

  private static void bindWhen(JComponent content, int condition, String name, Runnable body) {
    for (String stroke :
        Splitter.on(',').trimResults().split(STRINGS.getString(name + ".shortcut"))) {
      content.getInputMap(condition).put(KeyStroke.getKeyStroke(stroke), name);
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
