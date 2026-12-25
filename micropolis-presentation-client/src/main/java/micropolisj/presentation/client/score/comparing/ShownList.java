package micropolisj.presentation.client.score.comparing;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.online.ListRow;
import micropolisj.presentation.client.score.reading.BoardRequest;
import micropolisj.presentation.client.score.reading.BoardView;
import micropolisj.presentation.client.score.reading.OnlineRow;
import micropolisj.presentation.client.score.reading.RowKind;
import org.jspecify.annotations.Nullable;

/**
 * The list that is asked for, the last one that came for it and the marked row. It asks only while
 * the view is in sight and the player allows it.
 */
@RequiredArgsConstructor
final class ShownList {

  private final OnlineSources sources;

  private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

  private boolean inSight;

  private @Nullable BoardRequest request;

  private @Nullable BoardView list;

  /** The id of the marked entry, {@code null} for the own result or the first row. */
  private @Nullable String marked;

  Optional<BoardRequest> getRequest() {
    return Optional.ofNullable(request);
  }

  Optional<BoardView> getList() {
    return Optional.ofNullable(list);
  }

  int getSelected() {
    List<OnlineRow> rows = list == null ? List.of() : list.rows();
    int own = -1;
    int first = -1;
    for (int index = rows.size() - 1; index >= 0; index--) {
      OnlineRow row = rows.get(index);
      if (marked != null && marked.equals(entryId(row))) {
        return index;
      }
      if (row.kind() == RowKind.OWN) {
        own = index;
      }
      if (row.kind() != RowKind.GAP) {
        first = index;
      }
    }
    return own >= 0 ? own : Math.max(first, 0);
  }

  /** Comes into sight and asks for the list. */
  void enter(Optional<BoardRequest> next) {
    inSight = true;
    ask(next);
  }

  void leave() {
    inSight = false;
  }

  /** Asks for another list; the one before is dropped, but for the same request it stays. */
  void ask(Optional<BoardRequest> next) {
    if (!Objects.equals(next.orElse(null), request)) {
      request = next.orElse(null);
      list = null;
      marked = null;
    }
    BoardRequest asked = request;
    if (inSight && sources.setting().isOn() && asked != null) {
      sources.reader().show(asked, view -> answered(asked, view));
    }
    listeners.forEach(Runnable::run);
  }

  /** Asks only if it is another list, so that nothing is sent for what changes no list. */
  void follow(Optional<BoardRequest> next) {
    if (Objects.equals(next.orElse(null), request)) {
      listeners.forEach(Runnable::run);
    } else {
      ask(next);
    }
  }

  void select(int row) {
    if (list != null && row >= 0 && row < list.rows().size()) {
      marked = entryId(list.rows().get(row));
      listeners.forEach(Runnable::run);
    }
  }

  Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void answered(BoardRequest asked, BoardView view) {
    if (inSight && asked.equals(request)) {
      list = view;
      listeners.forEach(Runnable::run);
    }
  }

  private static @Nullable String entryId(OnlineRow row) {
    ListRow entry = row.entry();
    return entry == null ? null : entry.id();
  }
}
