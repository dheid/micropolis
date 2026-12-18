package micropolisj.presentation.client.keys;

import java.util.function.BooleanSupplier;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Tracks the Space key, which drags the map. It is taken away from the focused control only while
 * the map is meant, so that Space still presses buttons elsewhere. A front end feeds it with the
 * Space key events of its window before its controls see them; each method tells whether the event
 * was used.
 */
@RequiredArgsConstructor
public final class MapDragKey {
  private static final char SPACE = ' ';

  private final BooleanSupplier mapMeant;

  @Getter private boolean held;

  /** Space was pressed. */
  public boolean pressed() {
    if (!held && !mapMeant.getAsBoolean()) {
      return false;
    }
    held = true;
    return true;
  }

  /** Space was released. */
  public boolean released() {
    if (!held) {
      return false;
    }
    held = false;
    return true;
  }

  /** The character was typed, which is not given to a text field while Space drags the map. */
  public boolean typed(char character) {
    return held && character == SPACE;
  }

  /** Forgets the key, whose release the window does not see once it has lost the focus. */
  public void reset() {
    held = false;
  }
}
