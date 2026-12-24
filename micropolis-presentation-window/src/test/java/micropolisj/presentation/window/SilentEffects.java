package micropolisj.presentation.window;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.ToolFeedback;

final class SilentEffects implements ToolFeedback {
  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    return CompletableFuture.completedStage(true);
  }

  @Override
  public void queried(int x, int y) {
    // nothing to do
  }

  @Override
  public void built() {
    // nothing to do
  }

  @Override
  public void message(MicropolisMessage message) {
    // nothing to do
  }

  @Override
  public void sound(Sound sound, CityLocation location) {
    // nothing to do
  }

  @Override
  public void builtWith(MicropolisTool tool, CityLocation location) {
    // nothing to do
  }

  @Override
  public void strokeGrew(CityLocation at) {
    // nothing to do
  }
}
