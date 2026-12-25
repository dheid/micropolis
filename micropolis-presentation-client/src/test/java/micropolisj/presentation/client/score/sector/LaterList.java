package micropolisj.presentation.client.score.sector;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.presentation.client.score.LocalScores;

/** A list whose file a test finishes reading for one question after the other. */
final class LaterList implements Consumer<Consumer<LocalScores>> {

  @Getter(AccessLevel.PACKAGE)
  private final LocalScores scores = new LocalScores();

  private final List<Consumer<LocalScores>> waiting = new ArrayList<>();

  @Override
  public void accept(Consumer<LocalScores> task) {
    waiting.add(task);
  }

  /** The list is read for the question asked at this position, the first at 0. */
  void answer(int question) {
    waiting.get(question).accept(scores);
  }
}
