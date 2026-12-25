package micropolisj.presentation.client.score.reading;

import java.util.function.Consumer;

/** The online lists as one window asks for them. */
public interface ListReader {

  /** Shows a list instead of the one before; the listener gets each state of it. */
  void show(BoardRequest request, Consumer<BoardView> listener);

  /** Gives up what is on its way, because the lists are out of sight. */
  void drop();

  /** Asks nothing more, as the window closes. */
  void close();
}
