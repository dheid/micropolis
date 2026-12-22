package micropolisj.presentation.client.menu;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.prompt.DestructionPrompts;

/** Lets everything be destroyed. */
final class AlwaysConfirmed implements DestructionPrompts {

  @Override
  public CompletionStage<Boolean> confirmDisaster(Disaster disaster) {
    return CompletableFuture.completedStage(true);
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
