package micropolisj.presentation.client.score.listing;

import java.util.concurrent.CompletionStage;
import micropolisj.presentation.client.score.ScoreEntry;

/** Takes a result off the list of the player, if the player wants it. */
@FunctionalInterface
public interface ResultRemoval {

  /** Completes with whether the result was removed, on the thread of the user interface. */
  CompletionStage<Boolean> remove(ScoreEntry entry);
}
