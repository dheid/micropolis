package micropolisj.presentation.client.score.comparing;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import micropolisj.presentation.client.score.online.ListRow;
import micropolisj.presentation.client.score.online.ListedName;
import micropolisj.presentation.client.score.online.Platform;
import micropolisj.presentation.client.score.reading.BoardView;
import micropolisj.presentation.client.score.reading.ListProblem;
import micropolisj.presentation.client.score.reading.OnlineRow;
import micropolisj.presentation.client.score.reading.OwnStanding;
import micropolisj.presentation.client.score.reading.RowKind;
import org.jspecify.annotations.Nullable;

/** The lists the fake reader answers with. */
final class Lists {

  private Lists() {}

  static ListRow row(int rank, int value) {
    return new ListRow(
        rank,
        Comparing.publicationId(rank),
        new ListedName(1, 2, 1000 + rank),
        value,
        LocalDate.of(2027, 1, 4),
        Platform.ANDROID,
        "DE",
        "3.12.0",
        Comparing.facts());
  }

  static OnlineRow entry(int rank, int value) {
    return new OnlineRow(RowKind.ENTRY, rank, row(rank, value));
  }

  static OnlineRow gap() {
    return new OnlineRow(RowKind.GAP, null, null);
  }

  static OnlineRow listedOwn(int rank, int value) {
    return new OnlineRow(RowKind.OWN, rank, row(rank, value));
  }

  static OnlineRow unlistedOwn() {
    return new OnlineRow(RowKind.OWN, null, null);
  }

  /** A list that is up to date. */
  static BoardView list(int count, @Nullable OwnStanding own, OnlineRow... rows) {
    return new BoardView(
        /* known= */ true,
        /* loading= */ false,
        null,
        Comparing.NOW.minusSeconds(7200),
        Comparing.NOW,
        count,
        List.of(rows),
        own);
  }

  /** A list read earlier, with a newer one on the way or a reason why there is none. */
  static BoardView old(Instant readAt, boolean loading, @Nullable ListProblem problem) {
    return new BoardView(
        /* known= */ true, loading, problem, readAt, readAt, 1, List.of(entry(1, 900)), null);
  }

  static BoardView none(boolean loading, @Nullable ListProblem problem) {
    return new BoardView(/* known= */ false, loading, problem, null, null, 0, List.of(), null);
  }
}
