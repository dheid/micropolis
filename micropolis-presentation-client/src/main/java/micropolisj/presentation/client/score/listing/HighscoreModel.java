package micropolisj.presentation.client.score.listing;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;
import org.jspecify.annotations.Nullable;

/**
 * Decides everything the window of the highscores shows: the choices, the chosen board, its rows
 * and the marked one. It shows that it is reading until the list arrives. Only the thread of the
 * user interface may use it.
 */
public final class HighscoreModel {

  private final RunningCity city;

  private final Optional<ScoreBoard> asked;

  private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

  private @Nullable LocalScores scores;

  /** The board shown, {@code null} while there is no result. */
  private @Nullable ScoreBoard board;

  private int selected;

  private final OnlineResults online;

  private int questionsAnswered;

  /** A window that opens on the board of the city being played. */
  public HighscoreModel(RunningCity city) {
    this(city, Optional.empty());
  }

  /**
   * @param asked the board to open on, empty for the one of the city being played
   */
  public HighscoreModel(RunningCity city, Optional<ScoreBoard> asked) {
    this(city, asked, NoOnlineResults.NONE);
  }

  /**
   * @param online what the online lists say about the results
   */
  public HighscoreModel(RunningCity city, Optional<ScoreBoard> asked, OnlineResults online) {
    this.online = checkNotNull(online);
    this.city = checkNotNull(city);
    this.asked = checkNotNull(asked);
  }

  /** Takes up the list once it is read. */
  public void show(LocalScores list) {
    // a copy, so that the window shows one state of the list
    scores = list.copy();
    open(OpeningBoard.pick(list, city, asked).orElse(null));
  }

  /** Chooses the option with this index of a choice of the {@link #view()}. */
  public void choose(ScoreFilter filter, int option) {
    if (scores != null && board != null) {
      open(BoardChoices.choose(scores.boards(), board, filter, option));
    }
  }

  /** The board shown, empty before the list is read and without results. */
  public Optional<ScoreBoard> getBoard() {
    return Optional.ofNullable(board);
  }

  /**
   * Shows the results of this board, or those of the same board with or without aids if there are
   * only such; without any, the shown board stays.
   */
  public void setBoard(ScoreBoard other) {
    if (scores == null) {
      return;
    }
    List<ScoreBoard> boards = scores.boards();
    ScoreBoard twin =
        new ScoreBoard(
            other.category(), other.subject(), other.mode(), other.level(), !other.aided());
    Stream.of(other, twin)
        .filter(boards::contains)
        .findFirst()
        .filter(next -> !next.equals(board))
        .ifPresent(this::open);
  }

  /** Marks the row with this index. */
  public void select(int row) {
    selected = row;
    listeners.forEach(Runnable::run);
  }

  /** Calls the listener after every change; the result ends the subscription. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    Runnable unwatch = online.subscribe(listener);
    return () -> {
      listeners.remove(listener);
      unwatch.run();
    };
  }

  /** The marked result, empty without results. */
  public Optional<ScoreEntry> marked() {
    return scores == null || board == null
        ? Optional.empty()
        : Optional.of(scores.entries(board).get(selected));
  }

  /** A question about the marked result was answered, so the list takes the focus again. */
  public void questionAnswered() {
    questionsAnswered++;
    listeners.forEach(Runnable::run);
  }

  public HighscoreView view() {
    Optional<String> note =
        city.run().isPresent()
            ? Optional.empty()
            : Optional.of(HighscoreLabels.text("highscore.no_run"));
    if (scores == null || board == null) {
      return new HighscoreView(
          scores == null,
          List.of(),
          "",
          List.of(),
          0,
          List.of(),
          note,
          Optional.empty(),
          questionsAnswered,
          Optional.empty());
    }
    List<ScoreBoard> boards = scores.boards();
    ScoreBoard shown = board;
    List<ScoreEntry> entries = scores.entries(shown);
    String heading =
        HighscoreLabels.text(
            shown.category().isRace() ? "highscore.column.time" : "highscore.column.points");
    return new HighscoreView(
        /* reading= */ false,
        Arrays.stream(ScoreFilter.values())
            .map(filter -> HighscoreLabels.choice(boards, shown, filter))
            .toList(),
        heading,
        HighscoreRows.rows(entries, shown.category(), city.run(), online::word),
        selected,
        HighscoreRows.standing(entries, selected, shown.category()),
        note,
        Optional.of(ResultStory.told(entries, selected)),
        questionsAnswered,
        online.detail(entries.get(selected)));
  }

  /** Removes the marked result, if the removal is wanted. */
  public CompletionStage<@Nullable Void> removeMarked(ResultRemoval removal) {
    if (scores == null || board == null) {
      return CompletableFuture.completedStage(null);
    }
    ScoreEntry marked = scores.entries(board).get(selected);
    return removal
        .remove(marked)
        .<@Nullable Void>thenApply(removed -> {
          // stays on the board of the removed result while it has others, else opens another one
          questionsAnswered++;
          LocalScores list = checkNotNull(scores);
          if (removed) {
            list.remove(marked);
            int left = list.entries(marked.board()).size();
            if (left == 0) {
              open(OpeningBoard.pick(list, city, Optional.empty()).orElse(null));
              return null;
            }
            selected = Math.min(selected, left - 1);
          }
          listeners.forEach(Runnable::run);
          return null;
        });
  }

  /** Shows the board with the row of the city being played marked, or else its first. */
  private void open(@Nullable ScoreBoard next) {
    board = next;
    selected = 0;
    if (scores != null && next != null && city.run().isPresent()) {
      long own = city.run().orElseThrow().id();
      List<ScoreEntry> entries = scores.entries(next);
      for (int row = 0; row < entries.size(); row++) {
        if (entries.get(row).runId() == own) {
          selected = row;
        }
      }
    }
    listeners.forEach(Runnable::run);
  }
}
