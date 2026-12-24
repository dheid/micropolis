package micropolisj.presentation.client.keys;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tool.ToolSelection;
import org.jspecify.annotations.Nullable;

/**
 * The single letter keys of the original game: some take up a tool for as long as they are held,
 * two step through all tools. Releases are recognized by the key alone, so that a modifier pressed
 * in the meantime does not leave a tool stuck.
 */
public final class ToolKeys {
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
          MicropolisTool.WIDE_ROADS,
          MicropolisTool.CHALK,
          MicropolisTool.ERASER,
          MicropolisTool.STADIUM,
          MicropolisTool.PARK,
          MicropolisTool.SEAPORT,
          MicropolisTool.POWERPLANT,
          MicropolisTool.NUCLEAR,
          MicropolisTool.WIND,
          MicropolisTool.SOLAR,
          MicropolisTool.MUSEUM,
          MicropolisTool.TRAIN_STATION,
          MicropolisTool.STAGE,
          MicropolisTool.LARGE_PARK,
          MicropolisTool.CITY_HALL,
          MicropolisTool.LANDMARK,
          MicropolisTool.AIRPORT);

  private final ToolSelection tools;
  private final Map<String, MicropolisTool> holdKeys = new HashMap<>();
  private final String nextKey = keyName("main.next_tool");
  private final String previousKey = keyName("main.previous_tool");

  private @Nullable String heldKey;
  private @Nullable MicropolisTool remembered;

  public ToolKeys(ToolSelection tools) {
    this.tools = tools;
    for (MicropolisTool tool : ORDER) {
      if (STRINGS.containsKey("main.hold." + tool.name() + ".shortcut")) {
        holdKeys.put(keyName("main.hold." + tool.name()), tool);
      }
    }
  }

  /** The key that takes up {@code tool} while it is held, if the tool has one. */
  public static Optional<String> keyOf(MicropolisTool tool) {
    String name = "main.hold." + tool.name();
    return STRINGS.containsKey(name + ".shortcut") ? Optional.of(keyName(name)) : Optional.empty();
  }

  private static String keyName(String name) {
    return Shortcut.parse(STRINGS.getString(name + ".shortcut")).key();
  }

  /** Puts the held tool down, also when the window does not see the release of its key. */
  public void release() {
    if (heldKey != null) {
      heldKey = null;
      tools.select(remembered);
    }
  }

  /** Reacts to a key press; whether the key is one of the tool keys. */
  public boolean pressed(Shortcut press) {
    if (!press.isPlain()) {
      return false;
    }
    String key = press.key();
    MicropolisTool held = holdKeys.get(key);
    if (held != null) {
      hold(key, held);
    } else if (key.equals(nextKey)) {
      step(1);
    } else if (key.equals(previousKey)) {
      step(-1);
    } else {
      return false;
    }
    return true;
  }

  /** Reacts to the release of a key, whatever modifier is held by now. */
  public boolean released(String key) {
    if (!key.equals(heldKey)) {
      return false;
    }
    release();
    return true;
  }

  private void hold(String key, MicropolisTool tool) {
    // the auto-repeat of the keyboard presses the held key again and again
    if (key.equals(heldKey)) {
      return;
    }
    if (heldKey == null) {
      remembered = tools.selected();
    }
    heldKey = key;
    tools.select(tool);
  }

  private void step(int by) {
    MicropolisTool current = tools.selected();
    // with no tool in use, start at the end that the step comes from
    List<MicropolisTool> offered = ORDER.stream().filter(tools::offers).toList();
    int from = current == null ? (by > 0 ? -1 : 0) : offered.indexOf(current);
    tools.select(offered.get(Math.floorMod(from + by, offered.size())));
  }
}
