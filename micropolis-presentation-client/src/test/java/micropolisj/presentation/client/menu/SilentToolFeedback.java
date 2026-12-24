package micropolisj.presentation.client.menu;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.ToolFeedback;

/** Takes the feedback of the tools without showing it. */
final class SilentToolFeedback implements ToolFeedback {

  /** For a tool outcome that is never confirmed: no zone is at stake. */
  static DemolitionWarning nothingToWarnOf(ToolStroke stroke) {
    return new DemolitionWarning(0, /* undoable= */ false);
  }

  @Override
  public void queried(int x, int y) {
    // nobody looks
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    return CompletableFuture.completedStage(false);
  }

  @Override
  public void built() {
    // nobody looks
  }

  @Override
  public void message(MicropolisMessage message) {
    // nobody looks
  }

  @Override
  public void sound(Sound sound, CityLocation location) {
    // nobody listens
  }

  @Override
  public void builtWith(MicropolisTool tool, CityLocation location) {
    // nobody listens
  }

  @Override
  public void strokeGrew(CityLocation at) {
    // nobody listens
  }
}
