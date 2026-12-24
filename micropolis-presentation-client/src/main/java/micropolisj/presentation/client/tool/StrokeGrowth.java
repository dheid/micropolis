package micropolisj.presentation.client.tool;

import java.util.HashSet;
import java.util.Set;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.tool.ToolPreview;
import micropolisj.gameplay.tool.ToolTarget;

/** Follows which tiles the stroke being drawn would change, to notice when there are more. */
final class StrokeGrowth {
  private Set<CityLocation> taken = Set.of();

  /** A stroke begins with this plan. */
  void begin(ToolPreview plan) {
    taken = changedTiles(plan);
  }

  /**
   * Takes the plan of the stroke as drawn now.
   *
   * @return whether it would change tiles that the plan before did not, and can be built
   */
  boolean takesIn(ToolPreview plan, ToolTarget target) {
    Set<CityLocation> before = taken;
    taken = changedTiles(plan);
    return canBeBuilt(plan, target) && !before.containsAll(taken);
  }

  private static boolean canBeBuilt(ToolPreview plan, ToolTarget target) {
    CityRect area = plan.getBounds();
    return plan.getCost() > 0
        && plan.getCost() <= target.getTotalFunds()
        && area.getX() >= 0
        && area.getY() >= 0
        && area.getX() + area.getWidth() <= target.getWidth()
        && area.getY() + area.getHeight() <= target.getHeight();
  }

  private static Set<CityLocation> changedTiles(ToolPreview plan) {
    CityRect area = plan.getBounds();
    Set<CityLocation> changed = new HashSet<>();
    for (int x = area.getX(); x < area.getX() + area.getWidth(); x++) {
      for (int y = area.getY(); y < area.getY() + area.getHeight(); y++) {
        if (plan.getTile(x, y) != TileConstants.CLEAR) {
          changed.add(new CityLocation(x, y));
        }
      }
    }
    return changed;
  }
}
