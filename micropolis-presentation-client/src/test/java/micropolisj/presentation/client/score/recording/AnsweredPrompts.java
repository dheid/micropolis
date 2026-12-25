package micropolisj.presentation.client.score.recording;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.AccessLevel;
import lombok.Setter;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.prompt.DestructionPrompts;

/** Confirms at once, except a disaster that the test declines. */
final class AnsweredPrompts implements DestructionPrompts {
  @Setter(AccessLevel.PACKAGE)
  private boolean disasterConfirmed = true;

  @Override
  public CompletionStage<Boolean> confirmDisaster(Disaster disaster) {
    return CompletableFuture.completedStage(disasterConfirmed);
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    return CompletableFuture.completedStage(true);
  }

  @Override
  public CompletionStage<Boolean> confirmTimeTravel() {
    return CompletableFuture.completedStage(true);
  }

  @Override
  public CompletionStage<Boolean> confirmDiscardTimeline(String branchName) {
    return CompletableFuture.completedStage(true);
  }
}
