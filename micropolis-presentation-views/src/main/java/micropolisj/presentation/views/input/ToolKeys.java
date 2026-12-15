package micropolisj.presentation.views.input;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.KeyEventDispatcher;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import javax.swing.KeyStroke;
import javax.swing.MenuSelectionManager;
import javax.swing.text.JTextComponent;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tool.ToolSelection;
import org.jspecify.annotations.Nullable;

/**
 * The single letter keys of the original game: some take up a tool for as long as they are held,
 * two step through all tools. Releases are recognized by the key alone, so that a modifier pressed
 * in the meantime does not leave a tool stuck.
 */
public final class ToolKeys implements KeyEventDispatcher {
  // the order of the original, through which X and Z step
  private static final List<MicropolisTool> ORDER =
      List.of(
          MicropolisTool.RESIDENTIAL,
          MicropolisTool.COMMERCIAL,
          MicropolisTool.INDUSTRIAL,
          MicropolisTool.FIRE,
          MicropolisTool.QUERY,
          MicropolisTool.POLICE,
          MicropolisTool.WIRE,
          MicropolisTool.BULLDOZER,
          MicropolisTool.RAIL,
          MicropolisTool.ROADS,
          MicropolisTool.STADIUM,
          MicropolisTool.PARK,
          MicropolisTool.SEAPORT,
          MicropolisTool.POWERPLANT,
          MicropolisTool.NUCLEAR,
          MicropolisTool.AIRPORT);

  private static final int NONE = KeyEvent.VK_UNDEFINED;

  private final ToolSelection tools;
  private final Predicate<KeyEvent> meant;
  private final Map<Integer, MicropolisTool> holdKeys = new HashMap<>();
  private final int nextKey = keyCode("main.next_tool");
  private final int previousKey = keyCode("main.previous_tool");

  private int heldKey = NONE;
  private @Nullable MicropolisTool remembered;

  /**
   * @param meant whether a key press is meant for the game, not for a dialog
   */
  public ToolKeys(ToolSelection tools, Predicate<KeyEvent> meant) {
    this.tools = tools;
    this.meant = meant;
    for (MicropolisTool tool : ORDER) {
      if (STRINGS.containsKey("main.hold." + tool.name() + ".shortcut")) {
        holdKeys.put(keyCode("main.hold." + tool.name()), tool);
      }
    }
  }

  private static int keyCode(String name) {
    return KeyStroke.getKeyStroke(STRINGS.getString(name + ".shortcut")).getKeyCode();
  }

  /** Puts the held tool down, also when the window does not see the release of its key. */
  public void release() {
    if (heldKey != NONE) {
      heldKey = NONE;
      tools.select(remembered);
    }
  }

  @Override
  public boolean dispatchKeyEvent(KeyEvent event) {
    return switch (event.getID()) {
      case KeyEvent.KEY_PRESSED -> pressed(event);
      case KeyEvent.KEY_RELEASED -> released(event);
      default -> false;
    };
  }

  private boolean pressed(KeyEvent event) {
    if (!forTheGame(event)) {
      return false;
    }
    int key = event.getKeyCode();
    MicropolisTool held = holdKeys.get(key);
    if (held != null) {
      hold(key, held);
    } else if (key == nextKey) {
      step(1);
    } else if (key == previousKey) {
      step(-1);
    } else {
      return false;
    }
    return true;
  }

  private boolean forTheGame(KeyEvent event) {
    return event.getModifiersEx() == 0
        && !(event.getComponent() instanceof JTextComponent)
        && MenuSelectionManager.defaultManager().getSelectedPath().length == 0
        && meant.test(event);
  }

  private void hold(int key, MicropolisTool tool) {
    // the auto-repeat of the keyboard presses the held key again and again
    if (key == heldKey) {
      return;
    }
    if (heldKey == NONE) {
      remembered = tools.selected();
    }
    heldKey = key;
    tools.select(tool);
  }

  private void step(int by) {
    MicropolisTool current = tools.selected();
    // with no tool in use, start at the end that the step comes from
    int from = current == null ? (by > 0 ? -1 : 0) : ORDER.indexOf(current);
    tools.select(ORDER.get(Math.floorMod(from + by, ORDER.size())));
  }

  private boolean released(KeyEvent event) {
    if (heldKey == NONE || event.getKeyCode() != heldKey) {
      return false;
    }
    release();
    return true;
  }
}
