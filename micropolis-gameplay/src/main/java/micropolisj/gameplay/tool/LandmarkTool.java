package micropolisj.gameplay.tool;

import java.util.Arrays;
import java.util.Optional;
import micropolisj.gameplay.statistics.Landmark;

/**
 * Stroke of the tool that places the first landmark that the city has earned and that does not
 * stand on the map. One of each kind stands at most, and one that is gone can be placed again.
 */
class LandmarkTool extends ToolStroke {
  LandmarkTool(ToolTarget target, int xpos, int ypos) {
    super(target, MicropolisTool.LANDMARK, xpos, ypos);
  }

  /** Moves the landmark, because a stroke places a single one. */
  @Override
  public void dragTo(int xdest, int ydest) {
    setXpos(xdest);
    setYpos(ydest);
    super.dragTo(xdest, ydest);
  }

  @Override
  void apply1(ToolContext eff) {
    Optional<Landmark> next =
        Arrays.stream(Landmark.values())
            .filter(getTarget()::hasEarned)
            .filter(landmark -> !stands(landmark))
            .findFirst();
    if (next.isEmpty()) {
      eff.block(0, 0, PlacementProblem.NO_LANDMARK_LEFT);
      eff.setToolResult(ToolResult.UH_OH);
    } else if (eff.clearSpot(getTarget())) {
      eff.setTile(0, 0, next.get().getTile());
    }
  }

  private boolean stands(Landmark landmark) {
    for (int y = 0; y < getTarget().getHeight(); y++) {
      for (int x = 0; x < getTarget().getWidth(); x++) {
        if (getTarget().getTile(x, y) == landmark.getTile()) {
          return true;
        }
      }
    }
    return false;
  }
}
