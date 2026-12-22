package micropolisj.presentation.client.history;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.Optional;
import java.util.concurrent.CompletionStage;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.prompt.DestructionPrompts;

/** What the player of a test answers. */
final class Answers implements DestructionPrompts {

  @Getter @Setter private Optional<Integer> place = Optional.empty();
  @Setter private boolean confirmed = true;

  @Override
  public CompletionStage<Boolean> confirmDisaster(Disaster disaster) {
    return completedStage(confirmed);
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    return completedStage(confirmed);
  }

  @Override
  public CompletionStage<Boolean> confirmTimeTravel() {
    return completedStage(confirmed);
  }

  @Override
  public CompletionStage<Boolean> confirmDiscardTimeline(String branchName) {
    return completedStage(confirmed);
  }
}
