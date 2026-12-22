package micropolisj.presentation.client.prompt;

import java.util.concurrent.CompletionStage;
import micropolisj.gameplay.Disaster;

/** Asks the player before something is destroyed that cannot be brought back. */
public interface DestructionPrompts {
  CompletionStage<Boolean> confirmDisaster(Disaster disaster);

  CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning);

  /** Going back in time changes the whole city; the branch left stays in the timeline. */
  CompletionStage<Boolean> confirmTimeTravel();

  /** The moments of the discarded branch are gone for good. */
  CompletionStage<Boolean> confirmDiscardTimeline(String branchName);
}
