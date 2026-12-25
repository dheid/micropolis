package micropolisj.presentation.client.score.listing;

import java.util.Optional;
import micropolisj.presentation.client.score.ScoreEntry;

/**
 * What the online lists say about the results, for the window of the highscores. Only the thread of
 * the user interface may use it.
 */
public interface OnlineResults {

  /** The state of a published result in a few words, for its row. */
  Optional<String> word(ScoreEntry entry);

  /** What the details of a result say about publishing it, empty if there is nothing to say. */
  Optional<OnlineNote> detail(ScoreEntry entry);

  /** Calls the listener after every change; the result ends the subscription. */
  Runnable subscribe(Runnable listener);
}
