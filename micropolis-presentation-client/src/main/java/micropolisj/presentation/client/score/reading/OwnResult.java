package micropolisj.presentation.client.score.reading;

import java.util.Set;

/**
 * The result of the player that a board is asked about.
 *
 * @param value the points or weeks
 * @param ids the ids of its publications, by which it is found in a list; none if it was never sent
 */
public record OwnResult(int value, Set<String> ids) {

  /** Keeps a copy of the ids. */
  public OwnResult {
    ids = Set.copyOf(ids);
  }
}
