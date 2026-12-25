package micropolisj.presentation.playtest.verify;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.ToolFeedback;

/** Shows nothing to a player who is not there, and confirms every demolition. */
final class SilentToolFeedback implements ToolFeedback {

  @Override
  public void queried(int x, int y) {
    // no query is made by the recorder
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    return CompletableFuture.completedStage(true);
  }

  @Override
  public void built() {
    // silent
  }

  @Override
  public void message(MicropolisMessage message) {
    // silent
  }

  @Override
  public void sound(Sound sound, CityLocation location) {
    // silent
  }

  @Override
  public void builtWith(MicropolisTool tool, CityLocation location) {
    // silent
  }

  @Override
  public void strokeGrew(CityLocation at) {
    // silent
  }
}
