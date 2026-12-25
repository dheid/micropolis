package micropolisj.presentation.client.score.recording;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.AccessLevel;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.ToolFeedback;

/** Says and shows nothing, and answers the question before a demolition as the test sets it. */
final class SilentFeedback implements ToolFeedback {
  @Setter(AccessLevel.PACKAGE)
  private boolean demolitionConfirmed = true;

  @Override
  public void queried(int x, int y) {
    // no query here
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    return CompletableFuture.completedStage(demolitionConfirmed);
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
