package micropolisj.presentation.client.score.comparing;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import lombok.Getter;
import micropolisj.presentation.client.score.reading.BoardRequest;
import micropolisj.presentation.client.score.reading.BoardView;
import micropolisj.presentation.client.score.reading.ListReader;

/** Notes what is asked and answers when the test says so. */
final class FakeReader implements ListReader {

  @Getter private final List<BoardRequest> requests = new ArrayList<>();
  private final List<Consumer<BoardView>> listeners = new ArrayList<>();
  @Getter private final List<String> ends = new ArrayList<>();

  @Override
  public void show(BoardRequest request, Consumer<BoardView> listener) {
    requests.add(request);
    listeners.add(listener);
  }

  @Override
  public void drop() {
    ends.add("drop");
  }

  @Override
  public void close() {
    ends.add("close");
  }

  /** The answer for the last request. */
  void answer(BoardView view) {
    answerFor(listeners.size() - 1, view);
  }

  void answerFor(int request, BoardView view) {
    listeners.get(request).accept(view);
  }

  BoardRequest last() {
    return requests.getLast();
  }
}
