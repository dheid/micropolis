package micropolisj.presentation.client.score.reading;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.BoardPath;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.online.ListFiles;
import micropolisj.presentation.client.score.online.ListPage;
import micropolisj.presentation.client.score.online.ListSummary;
import org.jspecify.annotations.Nullable;

/** Takes the files of a requested list from the shelf and makes its view of them. */
@RequiredArgsConstructor
final class BoardLoader {

  private final ListShelf shelf;
  private final ListFiles files;

  /**
   * The view of the list.
   *
   * @param today the day in UTC, which names the list of this quarter and week
   * @param ask whether the server may still be asked, checked before each file
   */
  Loaded load(BoardRequest request, LocalDate today, BooleanSupplier ask) {
    String folder = folder(request, today);
    ScoreCategory category = request.board().category();
    String path = folder + "/summary.json";
    Shelved<ListSummary> summary =
        shelf.take(
            new ListFile<>(path, file -> files.summary(file, path, category)), ask.getAsBoolean());
    ListSummary content = summary.content();
    if (summary.missing()) {
      content = new ListSummary(path, Instant.EPOCH, 0, List.of(), List.of());
    }
    if (content == null) {
      return new Loaded(BoardView.unknown(/* loading= */ false, summary.problem()), summary.due());
    }
    shelf.dropPagesAfter(folder, content.pages().size());
    LoadedPages pages =
        new LoadedPages(
            shelf, number -> page(folder, category, number), ask, content.pages().size());
    pages.load(1);
    OwnResult own = request.own();
    Spot spot =
        Optional.ofNullable(own)
            .flatMap(new OwnSearch(content, pages, category)::find)
            .orElse(null);
    return new Loaded(
        view(summary, content, pages, category, own, spot), summary.due() || pages.isDue());
  }

  private static BoardView view(
      Shelved<ListSummary> summary,
      ListSummary content,
      LoadedPages pages,
      ScoreCategory category,
      @Nullable OwnResult own,
      @Nullable Spot spot) {
    BoardLayout layout = new BoardLayout(content, pages.getRows(), category);
    ListProblem problem = summary.problem() == null ? pages.getProblem() : summary.problem();
    return new BoardView(
        /* known= */ true,
        /* loading= */ false,
        problem,
        summary.missing() ? null : content.updated(),
        summary.readAt(),
        content.count(),
        layout.rows(spot),
        layout.standing(own, spot));
  }

  private ListFile<ListPage> page(String folder, ScoreCategory category, int number) {
    String path = folder + "/page-" + number + ".json";
    return new ListFile<>(path, file -> files.page(file, path, category, number));
  }

  private static String folder(BoardRequest request, LocalDate today) {
    ScoreBoard board = request.board();
    String span =
        board.category() == ScoreCategory.WEEKLY
            ? board.subject().toLowerCase(Locale.ROOT)
            : request.span().pathPart(today);
    return String.join("/", BoardPath.write(board), span, request.group().pathPart());
  }
}
