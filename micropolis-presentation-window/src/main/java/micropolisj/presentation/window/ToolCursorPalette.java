package micropolisj.presentation.window;

import java.awt.Color;
import java.util.ResourceBundle;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.render.ColorParser;
import micropolisj.subsystem.render.ToolCursorColors;

/**
 * The colors of the tool cursor, taken from the strings of the tool: {@code tool.<NAME>.border} and
 * {@code tool.<NAME>.bgcolor}, falling back to the colors that every tool shares ({@code tool.*}).
 */
final class ToolCursorPalette {
  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;
  private static final String KEY_PREFIX = "tool.";

  /** The name of the colors that every tool shares. */
  private static final String ANY_TOOL = "*";

  private ToolCursorPalette() {}

  /** The colors of the tool, or the shared ones where the tool names none of its own. */
  static ToolCursorColors forTool(MicropolisTool tool) {
    return colorsOf(tool.name());
  }

  /** The colors that every tool shares, for example for the keyboard cursor. */
  static ToolCursorColors plain() {
    return colorsOf(ANY_TOOL);
  }

  private static ToolCursorColors colorsOf(String tool) {
    return new ToolCursorColors(color(tool, ".border"), color(tool, ".bgcolor"));
  }

  private static Color color(String tool, String suffix) {
    String key = KEY_PREFIX + tool + suffix;
    return ColorParser.parseColor(
        STRINGS.getString(STRINGS.containsKey(key) ? key : KEY_PREFIX + ANY_TOOL + suffix));
  }
}
