package micropolisj.presentation.client.score.reading;

import java.nio.file.Path;
import java.security.PublicKey;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.online.ListFiles;
import micropolisj.presentation.client.score.publishing.OnlineKeys;

/**
 * The online lists as one window asks for them. It shows one list at a time: what the game read
 * last at once, and the answer of the server when it is there. Nothing is asked or read while the
 * setting is off, and nothing by itself.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class OnlineBoard implements ListReader {

  /** The room of the copies of the lists. */
  private static final long CACHE_BYTES = 5 * 1024 * 1024;

  /** The folder of the copies, in the folder of the game. */
  private static final String CACHE_FOLDER = "online-lists";

  private final BoardLoader loader;
  private final BooleanSupplier online;
  private final Clock clock;
  private final Executor requests;
  private final Executor ui;

  /** Counts the requests, so that the answer for an earlier one is dropped. */
  private final AtomicInteger shown = new AtomicInteger();

  private final AtomicBoolean closed = new AtomicBoolean();

  /**
   * The lists for one window, empty if the game was built without a key of the score server.
   *
   * @param system names another server for trying one out
   * @param folder the folder of the game
   * @param online whether the setting that allows reading the lists is on; asked from any thread
   * @param requests runs the requests away from the user interface; with more than one thread a
   *     list that is read does not wait for one that is on its way
   * @param ui the thread of the user interface, which calls this class and gets the views
   */
  public static Optional<OnlineBoard> ofGame(
      Properties system,
      Path folder,
      BooleanSupplier online,
      Clock clock,
      Executor requests,
      Executor ui) {
    return create(
        OnlineKeys.ofGame(),
        HttpListSource.ofGame(system),
        new ListCache(folder.resolve(CACHE_FOLDER), clock, CACHE_BYTES),
        online,
        clock,
        requests,
        ui);
  }

  static Optional<OnlineBoard> create(
      Collection<PublicKey> keys,
      ListSource source,
      ListCache cache,
      BooleanSupplier online,
      Clock clock,
      Executor requests,
      Executor ui) {
    if (keys.isEmpty()) {
      return Optional.empty();
    }
    ListShelf shelf = new ListShelf(new OnceAtATime(source), cache, clock);
    BoardLoader loader = new BoardLoader(shelf, new ListFiles(keys));
    return Optional.of(new OnlineBoard(loader, online, clock, requests, ui));
  }

  /**
   * Shows a list instead of the one before. The listener gets a view at once while the setting is
   * off, and otherwise on the thread of the user interface: first what the game has, and then, if
   * the server had to be asked, what it answered.
   */
  @Override
  public void show(BoardRequest request, Consumer<BoardView> listener) {
    int number = shown.incrementAndGet();
    if (online.getAsBoolean()) {
      requests.execute(() -> load(request, number, listener));
    } else {
      listener.accept(BoardView.unknown(/* loading= */ false, /* problem= */ null));
    }
  }

  /** Drops what is on its way, as no list is in sight. */
  @Override
  public void drop() {
    shown.incrementAndGet();
  }

  /** Drops what is on its way and asks nothing more, as the window closes. */
  @Override
  public void close() {
    closed.set(true);
  }

  private void load(BoardRequest request, int number, Consumer<BoardView> listener) {
    if (!isWanted(number)) {
      return;
    }
    LocalDate today = LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC);
    Loaded kept = loader.load(request, today, () -> false);
    deliver(kept.view().withLoading(kept.due()), number, listener);
    if (kept.due()) {
      Loaded latest = loader.load(request, today, () -> isWanted(number));
      deliver(latest.view(), number, listener);
    }
  }

  private void deliver(BoardView view, int number, Consumer<BoardView> listener) {
    ui.execute(() -> {
      if (isWanted(number)) {
        listener.accept(view);
      }
    });
  }

  private boolean isWanted(int number) {
    return !closed.get() && number == shown.get() && online.getAsBoolean();
  }
}
