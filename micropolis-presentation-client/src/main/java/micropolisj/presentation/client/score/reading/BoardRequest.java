package micropolisj.presentation.client.score.reading;

import static com.google.common.base.Preconditions.checkArgument;

import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.online.ListGroup;
import micropolisj.presentation.client.score.online.ListSpan;
import org.jspecify.annotations.Nullable;

/**
 * A list that is to be shown.
 *
 * @param board the board, of results without aids, as no other is online
 * @param span how far back the list reaches; a map of the week has its week only, whatever is asked
 * @param group whose results it holds
 * @param own the result of the player to place in it, if there is one
 */
public record BoardRequest(
    ScoreBoard board, ListSpan span, ListGroup group, @Nullable OwnResult own) {

  /** Refuses a board that has no list. */
  public BoardRequest {
    checkArgument(!board.aided(), "no list of aided results");
  }
}
