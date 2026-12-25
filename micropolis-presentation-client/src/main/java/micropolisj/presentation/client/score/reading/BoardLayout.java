package micropolisj.presentation.client.score.reading;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.online.ListRow;
import micropolisj.presentation.client.score.online.ListSummary;
import micropolisj.presentation.client.score.standing.BoardRows;
import org.jspecify.annotations.Nullable;

/**
 * The rows and the standing of a list. Count and pages come from the summary; place and share of
 * the own result from the page with its value, and only while that is missing is the share taken
 * from the percentiles of the summary, so that a place and a share never come from two runs of the
 * checker.
 */
@RequiredArgsConstructor
final class BoardLayout {

  private static final int TOP = 3;

  /** A share of fewer entries says nothing. */
  private static final int SHARED_FROM = 20;

  private static final int PERCENT = 100;

  private final ListSummary summary;
  private final NavigableMap<Integer, ListRow> entries;
  private final ScoreCategory category;

  List<OnlineRow> rows(@Nullable Spot spot) {
    if (spot == null) {
      return IntStream.rangeClosed(1, Math.min(TOP, summary.count()))
          .filter(entries::containsKey)
          .mapToObj(this::entry)
          .toList();
    }
    return around(spot);
  }

  /** The standing of the own result, {@code null} if none was asked about. */
  @Nullable OwnStanding standing(@Nullable OwnResult own, @Nullable Spot spot) {
    if (own == null) {
      return null;
    }
    if (spot == null) {
      int count = summary.count() + 1;
      return new OwnStanding(
          own.value(),
          /* place= */ null,
          count,
          percentileShare(own.value()),
          /* toNext= */ null,
          /* listed= */ false);
    }
    int count = count(spot);
    Integer share =
        summary.count() < SHARED_FROM
            ? null
            : Math.toIntExact(Math.ceilDiv((long) spot.place() * PERCENT, count));
    return new OwnStanding(spot.value(), spot.place(), count, share, toNext(spot), spot.listed());
  }

  /** The entries with the own result among them. */
  private int count(Spot spot) {
    return Math.max(summary.count() + (spot.listed() ? 0 : 1), spot.position());
  }

  private List<OnlineRow> around(Spot spot) {
    List<OnlineRow> rows = new ArrayList<>();
    boolean gap = false;
    for (OptionalInt position : BoardRows.around(count(spot), spot.position())) {
      OnlineRow row = position.isPresent() ? rowAt(spot, position.getAsInt()) : null;
      if (row == null) {
        gap = true;
        continue;
      }
      if (gap && !rows.isEmpty()) {
        rows.add(new OnlineRow(RowKind.GAP, /* rank= */ null, /* entry= */ null));
      }
      gap = false;
      rows.add(row);
    }
    return rows;
  }

  /** The row at that position, {@code null} while its entry is missing. */
  private @Nullable OnlineRow rowAt(Spot spot, int position) {
    if (position == spot.position()) {
      return ownRow(spot);
    }
    // below a result that is not an entry, the entries are one rank before their position
    int rank = !spot.listed() && position > spot.position() ? position - 1 : position;
    return entries.containsKey(rank) ? entry(rank) : null;
  }

  private OnlineRow ownRow(Spot spot) {
    return spot.listed()
        ? ownRow(spot.place(), entries.get(spot.position()))
        : ownRow(/* rank= */ null, /* row= */ null);
  }

  private static OnlineRow ownRow(@Nullable Integer rank, @Nullable ListRow row) {
    return new OnlineRow(RowKind.OWN, rank, row);
  }

  /** The row of the entry of that rank; equal values show the best rank among them. */
  private OnlineRow entry(int rank) {
    ListRow row = checkNotNull(entries.get(rank), "no entry of rank %s", rank);
    int shared =
        entries.values().stream()
            .filter(other -> other.value() == row.value())
            .findFirst()
            .orElse(row)
            .rank();
    return new OnlineRow(RowKind.ENTRY, shared, row);
  }

  private @Nullable Integer toNext(Spot spot) {
    ListRow above = entries.get(spot.place() - 1);
    return above == null || category.compare(above.value(), spot.value()) >= 0
        ? null
        : Math.abs(above.value() - spot.value()) + 1;
  }

  private @Nullable Integer percentileShare(int value) {
    List<Integer> percentiles = summary.percentiles();
    if (summary.count() < SHARED_FROM) {
      return null;
    }
    int percent =
        IntStream.range(0, percentiles.size())
            .filter(index -> category.compare(value, percentiles.get(index)) <= 0)
            .findFirst()
            .orElse(PERCENT);
    return Math.max(1, percent);
  }
}
