package micropolisj.presentation.client.tool;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.gameplay.move.RedoMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.move.UndoMove;
import micropolisj.gameplay.tool.PlacementProblem;
import micropolisj.gameplay.tool.ToolHistory;
import micropolisj.gameplay.tool.ToolPreview;
import micropolisj.gameplay.tool.ToolResult;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.gameplay.tool.ToolTarget;
import micropolisj.presentation.client.prompt.DemolitionWarning;

/**
 * Uses a tool on the city and tells the player what came of it; remembers the strokes, so that the
 * player can take them back and apply them again.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class ToolOutcome {
  private final Supplier<ToolTarget> target;
  private final Supplier<CityMap> map;
  private final ToolFeedback effects;

  /** Gets a line for each stroke, for the report of a problem. */
  private final Consumer<String> journal;

  /** What the player is told before a large building or a landmark is bulldozed. */
  private final Function<ToolStroke, DemolitionWarning> warnings;

  /** Gets each move that changed the city, for the run. */
  private final Consumer<PlayerMove> moves;

  private final ToolHistory history = new ToolHistory(ToolHistory.UNDO_LIMIT);

  public void query(CityLocation location) {
    if (map.get().testBounds(location.getX(), location.getY())) {
      effects.queried(location.getX(), location.getY());
    }
  }

  /** Tells the front end that the player took an action with a tool. */
  public void playerActed() {
    effects.playerActed();
  }

  /** Tells the front end that the stroke being drawn has taken in more tiles. */
  public void strokeGrew(CityLocation at) {
    effects.strokeGrew(at);
  }

  /**
   * Uses the tool; a large building or a landmark is bulldozed only once the player has confirmed
   * it.
   */
  public void apply(ToolStroke stroke) {
    if (!stroke.demolishesLargeBuilding() && !stroke.demolishesLandmark()) {
      applyNow(stroke);
      return;
    }
    effects
        .confirmDemolition(warnings.apply(stroke))
        .thenAccept(confirmed -> {
          if (confirmed) {
            applyNow(stroke);
          }
        });
  }

  private void applyNow(ToolStroke stroke) {
    CityLocation location = stroke.getLocation();
    ToolPreview plan = stroke.getPreview();
    ToolMove move =
        new ToolMove(
            stroke.getTool(),
            stroke.getXpos(),
            stroke.getYpos(),
            stroke.getXdest(),
            stroke.getYdest(),
            stroke.isStraight());
    ToolResult result = history.apply(stroke);
    // even a stroke that fails may draw from chance; only one of a tool that is not offered is
    // none, because it does nothing and a replay refuses it
    if (!plan.getProblem().equals(Optional.of(PlacementProblem.RULE_OFF))) {
      moves.accept(move);
    }
    journal.accept(
        stroke.getTool() + " at " + location.getX() + "," + location.getY() + ": " + result);
    switch (result) {
      case SUCCESS -> {
        effects.builtWith(stroke.getTool(), location);
        effects.built();
        effects.applied(stroke.getTool(), stroke.getBounds());
      }
      // a tool that reaches beyond the city finds nothing in the way, yet cannot build
      case UH_OH -> refuse(plan.getProblem(), location);
      case INSUFFICIENT_FUNDS -> {
        effects.message(MicropolisMessage.INSUFFICIENT_FUNDS);
        effects.sound(Sound.SORRY, location);
      }
      case NONE -> {
        if (plan.getProblem().isPresent()) {
          refuse(plan.getProblem(), location);
        }
      }
    }
  }

  /** Takes back the last stroke and refunds it, if there is one. */
  public void undo() {
    if (history.undo(target.get())) {
      moves.accept(new UndoMove());
      effects.built();
    }
  }

  /** Applies the stroke taken back last once more, or says that the city cannot pay for it. */
  public void redo() {
    if (history.redo(target.get())) {
      moves.accept(new RedoMove());
      effects.built();
    } else if (history.canRedo()) {
      effects.message(MicropolisMessage.INSUFFICIENT_FUNDS);
    }
  }

  /** Forgets the strokes, because another city is played. */
  public void forgetStrokes() {
    history.clear();
  }

  private void refuse(Optional<PlacementProblem> problem, CityLocation location) {
    effects.message(
        problem.map(ToolOutcome::explanation).orElse(MicropolisMessage.BEYOND_CITY_EDGE));
    effects.sound(Sound.UHUH, location);
  }

  private static MicropolisMessage explanation(PlacementProblem problem) {
    return switch (problem) {
      case WATER -> MicropolisMessage.CANNOT_BUILD_ON_WATER;
      case BUILDING -> MicropolisMessage.BUILDING_IN_THE_WAY;
      case OBSTACLE -> MicropolisMessage.BULLDOZE_FIRST;
      case RUBBLE -> MicropolisMessage.RUBBLE_IN_THE_WAY;
      case TREES -> MicropolisMessage.TREES_IN_THE_WAY;
      case RULE_OFF -> MicropolisMessage.TOOL_NOT_OFFERED;
      case NO_LANDMARK_LEFT -> MicropolisMessage.NO_LANDMARK_LEFT;
    };
  }
}
