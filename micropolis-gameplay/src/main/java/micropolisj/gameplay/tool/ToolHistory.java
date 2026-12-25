package micropolisj.gameplay.tool;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.ArrayDeque;
import java.util.Deque;
import micropolisj.foundation.map.CityRect;

/**
 * Applies strokes and remembers them, so that the player can take back a placement or a bulldozing
 * by mistake and do it again. It keeps the tiles of the area a stroke changed, before and after,
 * and the funds it cost; taking a stroke back refunds them. Undo is an aid beyond the original
 * game.
 */
public final class ToolHistory {
  /**
   * How many strokes a player can take back, enough for a slip and small in memory; a replay keeps
   * to it as the game does.
   */
  public static final int UNDO_LIMIT = 50;

  private final int limit;
  private final Deque<ToolEdit> done = new ArrayDeque<>();
  private final Deque<ToolEdit> undone = new ArrayDeque<>();

  /**
   * @param limit the number of strokes that can be taken back; older ones are forgotten
   */
  public ToolHistory(int limit) {
    checkArgument(limit > 0, "limit must be positive: %s", limit);
    this.limit = limit;
  }

  /** Applies the stroke and remembers it if it changed the city. */
  public ToolResult apply(ToolStroke stroke) {
    ToolTarget target = stroke.getTarget();
    CityRect area = stroke.getPreview().getBounds();
    if (!inside(target, area)) {
      return stroke.apply();
    }
    ToolEdit edit = new ToolEdit(target, area);
    ToolResult result = stroke.apply();
    if (result == ToolResult.SUCCESS) {
      edit.complete(target);
      remember(edit);
    }
    return result;
  }

  private void remember(ToolEdit edit) {
    undone.clear();
    done.push(edit);
    if (done.size() > limit) {
      done.removeLast();
    }
  }

  private static boolean inside(ToolTarget target, CityRect area) {
    return target.testBounds(area.getX(), area.getY())
        && target.testBounds(area.getX() + area.getWidth() - 1, area.getY() + area.getHeight() - 1);
  }

  /**
   * Takes back the last stroke: restores its tiles and refunds its cost.
   *
   * @return whether there was one
   */
  public boolean undo(ToolTarget target) {
    ToolEdit edit = done.poll();
    if (edit == null) {
      return false;
    }
    edit.undo(target);
    undone.push(edit);
    return true;
  }

  /**
   * Applies the stroke taken back last once more, if the city can pay for it.
   *
   * @return whether it was applied
   */
  public boolean redo(ToolTarget target) {
    ToolEdit edit = undone.peek();
    if (edit == null || !edit.redo(target)) {
      return false;
    }
    done.push(undone.pop());
    return true;
  }

  public boolean canUndo() {
    return !done.isEmpty();
  }

  public boolean canRedo() {
    return !undone.isEmpty();
  }

  /** Forgets all strokes, for example when another city is played. */
  public void clear() {
    done.clear();
    undone.clear();
  }
}
