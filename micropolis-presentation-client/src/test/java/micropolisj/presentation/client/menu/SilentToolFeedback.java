package micropolisj.presentation.client.menu;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.presentation.client.tool.ToolFeedback;

/** Takes the feedback of the tools without showing it. */
final class SilentToolFeedback implements ToolFeedback {

  @Override
  public void queried(int x, int y) {
    // nobody looks
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition() {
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
}
