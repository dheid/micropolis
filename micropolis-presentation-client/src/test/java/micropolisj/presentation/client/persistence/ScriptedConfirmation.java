package micropolisj.presentation.client.persistence;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.concurrent.CompletionStage;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.prompt.DestructionPrompts;

/** Answers the questions as the test says, and counts how often it is asked. */
final class ScriptedConfirmation implements DestructionPrompts {
  @Setter private boolean confirmed = true;

  @Getter(AccessLevel.PACKAGE)
  private int asked;

  @Override
  public CompletionStage<Boolean> confirmTimeTravel() {
    asked++;
    return completedStage(confirmed);
  }

  @Override
  public CompletionStage<Boolean> confirmDisaster(Disaster disaster) {
    return completedStage(false);
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    return completedStage(false);
  }

  @Override
  public CompletionStage<Boolean> confirmDiscardTimeline(String branchName) {
    return completedStage(confirmed);
  }
}
