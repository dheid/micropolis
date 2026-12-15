package micropolisj.presentation.window;

import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolPreview;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.gameplay.tool.ToolTarget;
import micropolisj.presentation.views.input.CursorTools;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import org.jspecify.annotations.Nullable;

/**
 * Applies the selected tool to the tiles the player names, with the mouse or with the keyboard: a
 * stroke begins at one tile, is drawn on to others and is applied as a whole.
 */
final class ToolController implements CursorTools {

  /** The cursor covers this one tile where no tool says how wide it is. */
  private static final int SINGLE_TILE = 1;

  private final MicropolisDrawingArea map;
  private final Supplier<ToolTarget> target;
  private final ToolOutcome outcome;

  @Setter(AccessLevel.PACKAGE)
  private @Nullable MicropolisTool tool;

  /** Whether the player asks for a straight line; only the mouse does, by holding Ctrl. */
  @Setter(AccessLevel.PACKAGE)
  private boolean straightLine;

  private @Nullable ToolStroke stroke;
  private @Nullable Runnable afterStroke;
  // the tile the tool was last used on, which the cursor returns to after a stroke
  private int lastX;
  private int lastY;
  // the tile asked about last, so that resting on it does not ask again
  private @Nullable CityLocation queried;

  ToolController(
      MicropolisDrawingArea map,
      Supplier<ToolTarget> target,
      Supplier<CityMap> tiles,
      ToolFeedback effects) {
    this.map = map;
    this.target = target;
    outcome = new ToolOutcome(tiles, effects);
  }

  /**
   * Aborts the stroke being drawn.
   *
   * @return whether there was one
   */
  boolean cancelStroke() {
    if (stroke == null) {
      return false;
    }
    stroke = null;
    straightLine = false;
    map.setToolPreview(null);
    map.clearToolCursor();
    return true;
  }

  /** Runs {@code action} now, or once the player has finished the stroke being drawn. */
  void whenIdle(Runnable action) {
    if (stroke == null) {
      action.run();
    } else {
      afterStroke = action;
    }
  }

  /** Answers what stands on that tile, whatever tool is selected. */
  void query(CityLocation at) {
    queried = at;
    outcome.query(at);
  }

  /** Answers it for the tile the pointer has moved on to, if that is another one. */
  void queryNext(CityLocation at) {
    if (!Objects.equals(at, queried)) {
      query(at);
    }
  }

  @Override
  public void showAt(int x, int y) {
    MicropolisTool current = tool;
    lastX = x;
    lastY = y;
    if (current == null) {
      map.setToolCursor(new CityRect(x, y, SINGLE_TILE, SINGLE_TILE), ToolCursorPalette.plain());
    } else {
      map.setToolCursor(
          current.areaAt(x, y), ToolCursorPalette.forTool(current), blockedAt(current, x, y));
    }
  }

  /** The tiles that would keep the tool from building if it were used here. */
  private Set<CityLocation> blockedAt(MicropolisTool current, int x, int y) {
    if (current == MicropolisTool.QUERY) {
      return Set.of();
    }
    return current.beginStroke(target.get(), x, y).getPreview().getBlocked().keySet();
  }

  @Override
  public void beginAt(int x, int y) {
    MicropolisTool current = tool;
    if (current == null) {
      return;
    }
    if (current == MicropolisTool.QUERY) {
      outcome.query(new CityLocation(x, y));
      stroke = null;
    } else {
      ToolStroke begun = current.beginStroke(target.get(), x, y);
      begun.setStraight(straightLine);
      stroke = begun;
      preview(begun);
    }
    lastX = x;
    lastY = y;
  }

  @Override
  public void drawTo(int x, int y) {
    ToolStroke drawn = stroke;
    boolean turned = drawn != null && drawn.isStraight() != straightLine;
    if (x == lastX && y == lastY && !turned) {
      return;
    }
    if (drawn != null) {
      drawn.setStraight(straightLine);
      drawn.dragTo(x, y);
      preview(drawn);
    } else if (tool == MicropolisTool.QUERY) {
      outcome.query(new CityLocation(x, y));
    }
    lastX = x;
    lastY = y;
  }

  @Override
  public void finishDrawing() {
    ToolStroke drawn = stroke;
    if (drawn != null) {
      // a line is straightened by the key that is held when it ends, as the original does
      drawn.setStraight(straightLine);
      // the stroke stays current while the player is asked, so that work waiting for it waits on
      outcome.apply(drawn);
      map.setToolPreview(null);
      stroke = null;
      straightLine = false;
    }
    showAt(lastX, lastY);
    if (afterStroke != null) {
      Runnable action = afterStroke;
      afterStroke = null;
      action.run();
    }
  }

  @Override
  public boolean isDrawing() {
    return stroke != null;
  }

  // the stroke keeps its tool, even if a key selects another one in the meantime
  private void preview(ToolStroke drawn) {
    ToolPreview plan = drawn.getPreview();
    map.setToolCursor(
        drawn.getBounds(), ToolCursorPalette.forTool(drawn.getTool()), plan.getBlocked().keySet());
    map.setToolPreview(plan);
  }
}
