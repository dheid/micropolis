package micropolisj.presentation.client.persistence;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.concurrent.CompletionStage;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.prompt.DestructionPrompts;

/** Answers the question about the checkpoint as the test says, and counts how often it is asked. */
final class ScriptedConfirmation implements DestructionPrompts {
  @Setter private boolean confirmed = true;

  @Getter(AccessLevel.PACKAGE)
  private int asked;

  @Override
  public CompletionStage<Boolean> confirmCheckpointRestore() {
    asked++;
    return completedStage(confirmed);
  }

  @Override
  public CompletionStage<Boolean> confirmDisaster(Disaster disaster) {
    return completedStage(false);
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition() {
    return completedStage(false);
  }
}
