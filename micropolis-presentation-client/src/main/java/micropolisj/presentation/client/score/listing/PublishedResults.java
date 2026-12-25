package micropolisj.presentation.client.score.listing;

import java.util.Optional;
import java.util.concurrent.CompletionStage;
import micropolisj.presentation.client.score.ScoreEntry;

/** What of the results of the player is on the Internet, and the way to take it back. */
public interface PublishedResults {

  /** Whether the result is on the Internet, or may be, and can be removed from it now. */
  boolean isPublished(ScoreEntry entry);

  /**
   * Asks the server to remove the result, without a question to the player.
   *
   * @return whether the server took the request; if not, nothing has changed
   */
  CompletionStage<Boolean> remove(ScoreEntry entry);

  /**
   * One line with the number of the entry and its deletion key, with which the maintainer can
   * remove it; empty for a result that cannot be removed.
   */
  Optional<String> keyLine(ScoreEntry entry);
}
