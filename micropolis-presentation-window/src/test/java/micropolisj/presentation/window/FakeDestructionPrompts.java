package micropolisj.presentation.window;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionStage;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.prompt.DestructionPrompts;

/** Answers the questions before destroying something the way a test tells it to. */
@Getter
public class FakeDestructionPrompts implements DestructionPrompts {
  @Setter private boolean disasterConfirmed;
  @Setter private boolean demolitionConfirmed;
  @Setter private boolean checkpointConfirmed;
  private final List<String> shown = new ArrayList<>();

  @Override
  public CompletionStage<Boolean> confirmDisaster(Disaster disaster) {
    shown.add(disaster.name() + "?");
    return completedStage(disasterConfirmed);
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    shown.add("demolish?");
    return completedStage(demolitionConfirmed);
  }

  @Override
  public CompletionStage<Boolean> confirmTimeTravel() {
    shown.add("checkpoint?");
    return completedStage(checkpointConfirmed);
  }

  @Override
  public CompletionStage<Boolean> confirmDiscardTimeline(String branchName) {
    return completedStage(false);
  }
}
