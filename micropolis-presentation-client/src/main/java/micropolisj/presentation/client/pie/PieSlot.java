package micropolisj.presentation.client.pie;

import micropolisj.gameplay.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;

/**
 * One direction of a pie menu: a tool, a submenu or nothing. {@code width} and {@code height} are
 * the size of the box of the entry in dp; {@code shiftX} and {@code shiftY} move it from its
 * direction, upwards being positive, as in {@code weditor.tcl} of the original.
 */
public record PieSlot(
    @Nullable MicropolisTool tool,
    @Nullable PieKind submenu,
    int width,
    int height,
    int shiftX,
    int shiftY) {

  private static final int ICON_PADDING = 10;
  private static final int SUBMENU_WIDTH = 92;
  private static final int SUBMENU_HEIGHT = 34;

  static PieSlot tool(MicropolisTool tool, int iconWidth, int iconHeight, int shiftX, int shiftY) {
    return new PieSlot(
        tool, null, iconWidth + ICON_PADDING, iconHeight + ICON_PADDING, shiftX, shiftY);
  }

  static PieSlot submenu(PieKind submenu) {
    return new PieSlot(null, submenu, SUBMENU_WIDTH, SUBMENU_HEIGHT, 0, 0);
  }

  // the place of a tool that does not exist yet (chalk and eraser), so that directions never move
  static PieSlot empty() {
    return new PieSlot(null, null, 0, 0, 0, 0);
  }

  /** Whether there is nothing to choose in this direction. */
  public boolean isEmpty() {
    return tool == null && submenu == null;
  }
}
