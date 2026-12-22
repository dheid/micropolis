package micropolisj.presentation.client.game;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.Setter;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.prompt.DestructionPrompts;

/**
 * Answers the questions before destructive actions as the test sets them, at once or when the stage
 * set with {@link #setAnswered} completes.
 */
final class FakeDestructionPrompts implements DestructionPrompts {
  @Setter private boolean disasterConfirmed = true;
  @Setter private CompletionStage<?> answered = CompletableFuture.completedStage(true);

  @Override
  public CompletionStage<Boolean> confirmDisaster(Disaster disaster) {
    return answered.thenApply(ignored -> disasterConfirmed);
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
