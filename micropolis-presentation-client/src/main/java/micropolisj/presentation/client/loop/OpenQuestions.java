package micropolisj.presentation.client.loop;

import java.util.function.Consumer;
import lombok.Setter;

/** Counts the questions to the player that wait for an answer, because one can ask the next. */
public final class OpenQuestions {
  /** Is told when the first question opens and when the last one is answered. */
  @Setter private Consumer<Boolean> listener = open -> {};

  private int count;

  void open() {
    if (count == 0) {
      listener.accept(true);
    }
    count++;
  }

  void close() {
    count--;
    if (count == 0) {
      listener.accept(false);
    }
  }
}
