package micropolisj.presentation.client.score.keeping;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;
import lombok.Getter;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.ScoreFile;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The list of the player, one for the whole game, and its file. Only the thread of the user
 * interface may use it; the file is read and written on the writer.
 */
public final class KeptScores implements ScoreList {

  private static final Logger LOG = LoggerFactory.getLogger(KeptScores.class);

  /** A disk that hangs must not keep the game from closing. */
  private static final int FINISH_SECONDS = 5;

  private final ScoreFile file;

  /** The records of the runs of the results. */
  @Getter private final KeptRecords records;

  private final Executor writer;

  private final CompletableFuture<LocalScores> read;

  /**
   * Starts reading the file.
   *
   * @param folder the folder of the game
   * @param clock dates a file that cannot be read and is set aside
   * @param writer runs one task after the other, away from the user interface
   */
  public KeptScores(Path folder, Clock clock, Executor writer) {
    file = new ScoreFile(folder, clock);
    this.writer = writer;
    records = new KeptRecords(folder, writer);
    read = CompletableFuture.supplyAsync(file::read, writer);
  }

  /** The results of the player; waits for the file if it is not read yet. */
  public LocalScores list() {
    return read.join();
  }

  @Override
  public List<ScoreEntry> entries(ScoreBoard board) {
    return list().entries(board);
  }

  @Override
  public void add(ScoreEntry entry) {
    ScoreBoard board = entry.board();
    List<ScoreEntry> before = entries(board);
    list().add(entry);
    before.stream().filter(old -> !entries(board).contains(old)).forEach(records::forget);
  }

  /**
   * Hands the list to the task once the file is read, without waiting for it.
   *
   * @param ui the thread of the user interface, which runs the task
   */
  public void whenRead(Consumer<LocalScores> task, Executor ui) {
    read.thenAcceptAsync(task, ui)
        .exceptionally(e -> {
          LOG.warn("Cannot show the highscores", e);
          return null;
        });
  }

  /**
   * Hands the list to the task at once if the file is read, and otherwise once it is, on the thread
   * of the user interface, without waiting for it. A window that opens with the list so has its
   * final size at once and opens in the middle of the screen.
   *
   * @return completes after the task, also after one that failed
   */
  public CompletionStage<@Nullable Void> onceRead(Consumer<LocalScores> task, Executor ui) {
    Function<LocalScores, @Nullable Void> run =
        list -> {
          task.accept(list);
          return null;
        };
    CompletionStage<@Nullable Void> done =
        read.isDone()
            ? read.<@Nullable Void>thenApply(run)
            : read.<@Nullable Void>thenApplyAsync(run, ui);
    return done.exceptionally(e -> {
      LOG.warn("Cannot use the highscores", e);
      return null;
    });
  }

  /** Writes the list as it is now, later. */
  @Override
  public void save() {
    LocalScores snapshot = list().copy();
    writer.execute(() -> write(snapshot));
  }

  /**
   * Writes the list as it is now, later, and says whether that worked, for what must be on disk
   * before anything else happens.
   */
  public CompletionStage<Boolean> saveAndTell() {
    LocalScores snapshot = list().copy();
    return CompletableFuture.supplyAsync(() -> write(snapshot), writer);
  }

  /** Forgets the result and writes the list, later. */
  public void remove(ScoreEntry entry) {
    list().remove(entry);
    records.forget(entry);
    save();
  }

  /** Waits until everything given to the writer is done, before the game ends. */
  public void finish() {
    CompletableFuture.runAsync(() -> {}, writer)
        .orTimeout(FINISH_SECONDS, TimeUnit.SECONDS)
        .exceptionally(e -> {
          LOG.warn("The highscores may not have been written", e);
          return null;
        })
        .join();
  }

  private boolean write(LocalScores scores) {
    try {
      file.write(scores);
      return true;
    } catch (IOException e) {
      LOG.warn("Cannot write the highscores", e);
      return false;
    }
  }
}
