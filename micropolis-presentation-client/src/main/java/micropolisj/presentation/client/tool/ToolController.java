package micropolisj.presentation.client.tool;

import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolPreview;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.gameplay.tool.ToolTarget;
import micropolisj.presentation.client.chalk.ChalkPen;
import micropolisj.presentation.client.chalk.ChalkPoint;
import org.jspecify.annotations.Nullable;

/**
 * Applies the selected tool to the tiles the player names, with the mouse or with the keyboard: a
 * stroke begins at one tile, is drawn on to others and is applied as a whole.
 */
public final class ToolController implements PointerTools {

  /** The cursor covers this one tile where no tool says how wide it is. */
  private static final int SINGLE_TILE = 1;

  private final ToolMapView map;
  private final Supplier<ToolTarget> target;
  private final ToolOutcome outcome;
  private final StationReachCursor reachCursor;
  private final SiteNeedCursor needCursor;
  private final StrokeGrowth growth = new StrokeGrowth();

  @Getter(onMethod_ = @Override)
  private final ChalkPen pen;

  private @Nullable MicropolisTool tool;

  /** Whether the player asks for a straight line; only the mouse does, by holding Ctrl. */
  @Setter(AccessLevel.PUBLIC)
  private boolean straightLine;

  /** Whether the player asks to bulldoze instead of using the selected tool, by holding Shift. */
  @Setter(AccessLevel.PUBLIC)
  private boolean bulldozing;

  /** Gets each finished stroke first; takes none unless a front end offers previews. */
  @Setter(AccessLevel.PUBLIC)
  private StrokePreview previews = finished -> false;

  private @Nullable ToolStroke stroke;
  private @Nullable Runnable afterStroke;
  // the tile the tool was last used on, which the cursor returns to after a stroke
  private int lastX;
  private int lastY;
  // the tile asked about last, so that resting on it does not ask again
  private @Nullable CityLocation queried;

  public ToolController(
      ToolMapView map, Supplier<ToolTarget> target, ToolOutcome outcome, ChalkPen pen) {
    this.map = map;
    this.target = target;
    this.outcome = outcome;
    this.pen = pen;
    reachCursor = new StationReachCursor(map, target);
    needCursor = new SiteNeedCursor(target);
  }

  /** Takes up the tool that the player chose, or none. */
  public void setTool(@Nullable MicropolisTool chosen) {
    if (chosen != tool) {
      outcome.playerActed();
      previews.toolChanged();
      // the reach of the old tool would stay until the pointer moves again
      map.hideReach();
      map.hideNeeds();
    }
    tool = chosen;
    pen.take(chosen);
  }

  /**
   * Aborts the stroke being drawn.
   *
   * @return whether there was one
   */
  public boolean cancelStroke() {
    if (!isDrawing()) {
      return false;
    }
    pen.discard();
    stroke = null;
    straightLine = false;
    bulldozing = false;
    map.hidePreview();
    map.hideCursor();
    return true;
  }

  /** Runs {@code action} now, or once the player has finished the stroke being drawn. */
  public void whenIdle(Runnable action) {
    if (isDrawing()) {
      afterStroke = action;
    } else {
      action.run();
    }
  }

  /** Answers what stands on that tile, whatever tool is selected. */
  @Override
  public void query(CityLocation at) {
    queried = new CityLocation(at.getX(), at.getY());
    outcome.query(at);
  }

  /** Answers it for the tile the pointer has moved on to, if that is another one. */
  @Override
  public void queryNext(CityLocation at) {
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
      CityRect single = new CityRect(x, y, SINGLE_TILE, SINGLE_TILE);
      map.showCursor(single, null, Set.of(), needCursor.missing(null, single, Set.of()));
      reachCursor.show(null, single, Set.of());
    } else {
      // the tiles that would keep the tool from building if it were used here
      Set<CityLocation> blocked =
          current.changesCity()
              ? current.beginStroke(target.get(), x, y).getPreview().getBlocked().keySet()
              : Set.of();
      CityRect area = current.areaAt(x, y);
      map.showCursor(area, current, blocked, needCursor.missing(current, area, blocked));
      reachCursor.show(current, area, blocked);
    }
  }

  @Override
  public void beginAt(int x, int y) {
    MicropolisTool current = bulldozing ? MicropolisTool.BULLDOZER : tool;
    if (current == null) {
      return;
    }
    if (current != MicropolisTool.QUERY || pen.isInHand()) {
      outcome.playerActed();
    }
    if (!bulldozing && pen.isInHand()) {
      pen.down(ChalkPoint.centreOf(x, y));
    } else if (current == MicropolisTool.QUERY) {
      outcome.query(new CityLocation(x, y));
      stroke = null;
    } else {
      ToolStroke begun = current.beginStroke(target.get(), x, y);
      begun.setStraight(straightLine);
      stroke = begun;
      growth.begin(preview(begun));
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
    if (pen.isDown()) {
      pen.moveTo(ChalkPoint.centreOf(x, y));
    } else if (drawn != null) {
      drawn.setStraight(straightLine);
      drawn.dragTo(x, y);
      if (growth.takesIn(preview(drawn), drawn.getTarget())) {
        outcome.strokeGrew(new CityLocation(x, y));
      }
    } else if (tool == MicropolisTool.QUERY) {
      outcome.query(new CityLocation(x, y));
    }
    lastX = x;
    lastY = y;
  }

  @Override
  public void finishDrawing() {
    pen.lift();
    ToolStroke drawn = stroke;
    if (drawn != null) {
      // a line is straightened by the key that is held when it ends, as the original does
      drawn.setStraight(straightLine);
      // the stroke stays current while the player is asked, so that work waiting for it waits on
      if (!previews.takes(drawn)) {
        outcome.apply(drawn);
      }
      map.hidePreview();
      stroke = null;
      straightLine = false;
    }
    bulldozing = false;
    showAt(lastX, lastY);
    if (afterStroke != null) {
      Runnable action = afterStroke;
      afterStroke = null;
      action.run();
    }
  }

  @Override
  public boolean isDrawing() {
    return stroke != null || pen.isDown();
  }

  // the stroke keeps its tool, even if a key selects another one in the meantime
  private ToolPreview preview(ToolStroke drawn) {
    ToolPreview plan = drawn.getPreview();
    CityRect bounds = drawn.getBounds();
    Set<CityLocation> blocked = plan.getBlocked().keySet();
    map.showCursor(bounds, drawn.getTool(), blocked);
    map.showPreview(plan);
    reachCursor.show(drawn.getTool(), bounds, blocked);
    return plan;
  }
}
