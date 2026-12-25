package micropolisj.presentation.client.score.reading;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.online.ListRow;
import micropolisj.presentation.client.score.online.ListSummary;
import micropolisj.presentation.client.score.online.PageRange;

/** Finds the result of the player in a list, loading as few pages as that takes. */
@RequiredArgsConstructor
final class OwnSearch {

  /** How many more pages of equal values are searched for a publication. */
  private static final int MORE_PAGES = 4;

  private static final int NEIGHBORS = 2;

  private final ListSummary summary;
  private final LoadedPages pages;
  private final ScoreCategory category;

  /**
   * Where the result stands, with the pages of its neighbors loaded; empty while the page that
   * tells it is missing.
   */
  Optional<Spot> find(OwnResult own) {
    if (summary.count() == 0) {
      return Optional.of(new Spot(own.value(), 1, 1, /* listed= */ false));
    }
    int home = home(own.value());
    pages.load(home);
    loadEqualPages(own, home);
    Optional<Spot> spot = published(own).or(() -> unpublished(own.value(), home));
    spot.ifPresent(this::loadNeighbors);
    return spot;
  }

  /** The first page on which not every value is better, or the last one. */
  private int home(int value) {
    List<PageRange> ranges = summary.pages();
    return 1
        + IntStream.range(0, ranges.size())
            .filter(index -> category.compare(ranges.get(index).last(), value) >= 0)
            .findFirst()
            .orElse(ranges.size() - 1);
  }

  private void loadEqualPages(OwnResult own, int home) {
    List<PageRange> ranges = summary.pages();
    for (int number = home + 1;
        number <= Math.min(ranges.size(), home + MORE_PAGES)
            && !own.ids().isEmpty()
            && published(own).isEmpty()
            && ranges.get(number - 1).first() == own.value();
        number++) {
      pages.load(number);
    }
  }

  private Optional<Spot> published(OwnResult own) {
    return pages.getRows().values().stream()
        .filter(row -> own.ids().contains(row.id()))
        .findFirst()
        .map(row -> new Spot(row.value(), firstRank(row.value()), row.rank(), /* listed= */ true));
  }

  private Optional<Spot> unpublished(int value, int home) {
    int before = (home - 1) * LoadedPages.PAGE_SIZE;
    List<ListRow> rows =
        List.copyOf(
            pages
                .getRows()
                .subMap(before + 1, /* fromInclusive= */ true, before + LoadedPages.PAGE_SIZE, true)
                .values());
    if (rows.isEmpty()) {
      return Optional.empty();
    }
    int place =
        rows.stream()
            .filter(row -> category.compare(row.value(), value) >= 0)
            .findFirst()
            .map(ListRow::rank)
            .orElse(rows.getLast().rank() + 1);
    return Optional.of(new Spot(value, place, place, /* listed= */ false));
  }

  private int firstRank(int value) {
    return pages.getRows().values().stream()
        .filter(row -> row.value() == value)
        .findFirst()
        .orElseThrow()
        .rank();
  }

  private void loadNeighbors(Spot spot) {
    pages.loadRank(spot.place() - 1);
    pages.loadRank(spot.position() - NEIGHBORS);
    pages.loadRank(Math.min(summary.count(), spot.position() + NEIGHBORS));
  }
}
