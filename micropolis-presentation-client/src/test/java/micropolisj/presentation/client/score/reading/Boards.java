package micropolisj.presentation.client.score.reading;

import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.file.Path;
import java.security.PublicKey;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.stream.IntStream;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.online.ListGroup;
import micropolisj.presentation.client.score.online.ListSpan;
import org.jspecify.annotations.Nullable;

/** An online board with a fake server, whose tasks run at once unless the test holds them. */
final class Boards {

  static final ScoreBoard BOARD =
      new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ false);

  @Getter private final FakeLists server = new FakeLists();
  @Getter private final SteppingClock clock = new SteppingClock();
  @Getter private final List<BoardView> views = new ArrayList<>();
  @Getter private final Queue<Runnable> held = new ArrayDeque<>();
  @Setter private boolean online = true;
  @Setter private boolean holding;
  private final Path folder;
  private final PublicKey[] keys;

  Boards(Path folder) {
    this.folder = folder;
    keys = new PublicKey[] {server.getKeys().getPublic()};
  }

  /** A game that was started anew, which has only its copies. */
  OnlineBoard open(PublicKey... trusted) {
    return OnlineBoard.create(
            List.of(trusted.length == 0 ? keys : trusted),
            server,
            new ListCache(folder, clock, 5_000_000),
            () -> online,
            clock,
            task -> {
              if (holding) {
                held.add(task);
              } else {
                task.run();
              }
            },
            Runnable::run)
        .orElseThrow();
  }

  static BoardRequest request(@Nullable OwnResult own) {
    return new BoardRequest(BOARD, ListSpan.ALL, ListGroup.everyone(), own);
  }

  static OwnResult unpublished(int value) {
    return new OwnResult(value, Set.of());
  }

  static OwnResult published(int value, int rank) {
    return new OwnResult(value, Set.of(FakeEntries.entryId(rank)));
  }

  /** The points {@code 10 * count} down to 10, so that rank r has {@code 10 * (count + 1 - r)}. */
  static int[] falling(int count) {
    return IntStream.range(0, count).map(index -> 10 * (count - index)).toArray();
  }

  /** Lets some time pass, so that the copies are not fresh any more. */
  void later() {
    clock.pass(Duration.ofMinutes(5));
  }

  /** Shows the list and returns the last thing that was drawn. */
  BoardView show(@Nullable OwnResult own) {
    open().show(request(own), views::add);
    return views.getLast();
  }

  /** Shows the list and returns where the own result stands. */
  OwnStanding standing(OwnResult own) {
    return checkNotNull(show(own).own());
  }

  /** The rows as short texts: the rank and the value, {@code *} for the own one, {@code …}. */
  static List<String> rows(BoardView view) {
    return view.rows().stream()
        .map(row -> {
          if (row.kind() == RowKind.GAP) {
            return "…";
          }
          String rank = row.rank() == null ? "-" : row.rank().toString();
          return row.kind() == RowKind.OWN ? "*" + rank : rank;
        })
        .toList();
  }
}
