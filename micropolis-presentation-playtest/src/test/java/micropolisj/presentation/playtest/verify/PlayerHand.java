package micropolisj.presentation.playtest.verify;

import micropolisj.gameplay.City;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.move.DisasterMove;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.score.recording.MoveRecorder;
import micropolisj.presentation.client.tool.ToolOutcome;

/**
 * What the player does with the hand: strokes with the tools, taking them back and applying them
 * again, and a fire. Each action goes through the classes of the game, which note it.
 */
final class PlayerHand {

  /** The width of the demolition warning the game gives; the test player answers it with yes. */
  private static final int DEMOLITION_WIDTH = 18;

  private final City city;
  private final MoveRecorder recorder;
  private final ToolOutcome tools;

  PlayerHand(City city, MoveRecorder recorder) {
    this.city = city;
    this.recorder = recorder;
    tools =
        new ToolOutcome(
            city::getToolTarget,
            city::getCityMap,
            new SilentToolFeedback(),
            line -> {},
            stroke -> new DemolitionWarning(DEMOLITION_WIDTH, /* undoable= */ false),
            recorder::note);
  }

  /** A stroke of a tool from one tile to another, as the player makes it with the mouse. */
  void stroke(MicropolisTool tool, int x, int y, int toX, int toY) {
    ToolStroke stroke = tool.beginStroke(city.getToolTarget(), x, y);
    stroke.dragTo(toX, toY);
    tools.apply(stroke);
  }

  void undo() {
    tools.undo();
  }

  void redo() {
    tools.redo();
  }

  /** A fire, which the game notes before it brings it. */
  void fire() {
    recorder.note(new DisasterMove(Disaster.FIRE));
    city.getDisasters().fire();
  }
}
