package micropolisj.presentation.window;

import java.util.function.Consumer;
import micropolisj.presentation.client.score.reading.BoardRequest;
import micropolisj.presentation.client.score.reading.BoardView;
import micropolisj.presentation.client.score.reading.ListReader;

/** A reader that never answers. */
final class SilentReader implements ListReader {
  @Override
  public void show(BoardRequest request, Consumer<BoardView> listener) {
    // a server that never answers
  }

  @Override
  public void drop() {
    // nothing is on its way
  }

  @Override
  public void close() {
    // nothing to let go of
  }
}
