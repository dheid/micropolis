package micropolisj.presentation.client.score.reading;

import java.time.Instant;
import java.util.List;
import lombok.With;
import org.jspecify.annotations.Nullable;

/**
 * Everything to draw of an online list; nothing is left to compute.
 *
 * @param known whether there is a list, which may be an empty one; without it only {@code loading}
 *     and {@code problem} say something
 * @param loading whether a newer list may still come
 * @param problem why the list is missing or older than it could be, {@code null} if it is not
 * @param updated when the checker last changed the list, {@code null} for one the server does not
 *     have
 * @param readAt when the game read what is shown, {@code null} if there is nothing
 * @param count the entries of the list
 * @param rows the three best and the own result with two neighbors above and below, with gaps
 * @param own where the result of the player stands, {@code null} if none was asked about
 */
public record BoardView(
    boolean known,
    @With boolean loading,
    @Nullable ListProblem problem,
    @Nullable Instant updated,
    @Nullable Instant readAt,
    int count,
    List<OnlineRow> rows,
    @Nullable OwnStanding own) {

  /** Keeps a copy of the rows. */
  public BoardView {
    rows = List.copyOf(rows);
  }

  /** A view without a list. */
  static BoardView unknown(boolean loading, @Nullable ListProblem problem) {
    return new BoardView(
        /* known= */ false,
        loading,
        problem,
        /* updated= */ null,
        /* readAt= */ null,
        /* count= */ 0,
        List.of(),
        /* own= */ null);
  }
}
