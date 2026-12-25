package micropolisj.presentation.playtest.verify;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.online.ListContent;
import micropolisj.presentation.client.score.online.ListGroup;
import micropolisj.presentation.client.score.online.ListPage;
import micropolisj.presentation.client.score.online.ListRow;
import micropolisj.presentation.client.score.online.ListSpan;
import micropolisj.presentation.client.score.online.ListSummary;
import micropolisj.presentation.client.score.online.PageRange;
import micropolisj.presentation.client.score.online.RunStatus;

/**
 * All files that the entries and the statuses give. Each is told when it changed only when it is
 * written, so the builder answers it as a function of that time.
 */
final class ListBuilder {

  private static final int PAGE = 100;

  private static final int PERCENT = 100;

  private final Map<String, Function<Instant, ListContent>> files = new LinkedHashMap<>();

  /**
   * The files by their paths.
   *
   * @param entries all entries, in the order they came in
   */
  Map<String, Function<Instant, ListContent>> build(
      List<ListedEntry> entries, List<StatusNote> statuses) {
    Map<String, List<ListedEntry>> lists =
        entries.stream()
            .flatMap(entry -> listsOf(entry).map(list -> Map.entry(list, entry)))
            .collect(
                Collectors.groupingBy(
                    Map.Entry::getKey,
                    TreeMap::new,
                    Collectors.mapping(Map.Entry::getValue, Collectors.toList())));
    lists.forEach(this::addList);
    statuses.forEach(this::addStatus);
    return files;
  }

  private static Stream<String> listsOf(ListedEntry entry) {
    ScoreBoard board = entry.scoreBoard();
    LocalDate day = entry.day();
    Stream<String> spans =
        board.category() == ScoreCategory.WEEKLY
            ? Stream.of(board.subject().toLowerCase(Locale.ROOT))
            : Stream.of(ListSpan.values()).map(span -> span.pathPart(day));
    return spans.flatMap(
        span -> groupsOf(entry).map(group -> entry.board() + "/" + span + "/" + group.pathPart()));
  }

  private static Stream<ListGroup> groupsOf(ListedEntry entry) {
    String country = entry.country();
    String group = entry.group();
    return Stream.of(
            Stream.of(ListGroup.everyone(), ListGroup.platform(entry.platform())),
            Stream.ofNullable(country).map(ListGroup::country),
            Stream.ofNullable(group).map(ListGroup::friends))
        .flatMap(Function.identity());
  }

  private void addList(String list, List<ListedEntry> entries) {
    ScoreCategory category = entries.getFirst().scoreBoard().category();
    // the sort is stable, so that of one day the entry that came in first stays first
    Comparator<ListedEntry> best = Comparator.comparing(ListedEntry::value, category::compare);
    List<ListedEntry> sorted =
        entries.stream().sorted(best.thenComparing(ListedEntry::day)).toList();
    List<Integer> percentiles =
        IntStream.rangeClosed(0, PERCENT).mapToObj(p -> valueAt(sorted, p)).toList();
    List<PageRange> pages = new ArrayList<>();
    for (int from = 0; from < sorted.size(); from += PAGE) {
      int to = Math.min(from + PAGE, sorted.size());
      pages.add(new PageRange(sorted.get(from).value(), sorted.get(to - 1).value()));
      addPage(list + "/page-" + (from / PAGE + 1) + ".json", sorted, from, to);
    }
    String summary = list + "/summary.json";
    files.put(
        summary, updated -> new ListSummary(summary, updated, sorted.size(), percentiles, pages));
  }

  private void addPage(String path, List<ListedEntry> sorted, int from, int to) {
    List<ListRow> rows =
        IntStream.range(from, to).mapToObj(index -> row(index + 1, sorted.get(index))).toList();
    files.put(path, updated -> new ListPage(path, updated, rows));
  }

  /** The value of the entry at p percent of the list, the best one first. */
  private static int valueAt(List<ListedEntry> sorted, int percent) {
    int rank = Math.max(1, (percent * sorted.size() + PERCENT - 1) / PERCENT);
    return sorted.get(rank - 1).value();
  }

  private static ListRow row(int rank, ListedEntry entry) {
    return new ListRow(
        rank,
        entry.id(),
        entry.name(),
        entry.value(),
        entry.day(),
        entry.platform(),
        entry.country(),
        entry.version(),
        entry.facts());
  }

  private void addStatus(StatusNote note) {
    String path = "status/" + note.id() + ".json";
    files.put(path, updated -> new RunStatus(path, updated, note.state(), note.reason()));
  }
}
