package micropolisj.gui;

import java.awt.KeyEventDispatcher;
import java.awt.event.KeyEvent;
import java.util.function.BooleanSupplier;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Tracks the Space key, which drags the map. It is taken away from the focused control only while
 * the map is meant, so that Space still presses buttons elsewhere.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class SpaceKey implements KeyEventDispatcher {
  private final BooleanSupplier mapMeant;

  @Getter(AccessLevel.PACKAGE)
  private boolean held;

  /** Forgets the key, whose release the window does not see once it has lost the focus. */
  void reset() {
    held = false;
  }

  @Override
  public boolean dispatchKeyEvent(KeyEvent event) {
    return switch (event.getID()) {
      case KeyEvent.KEY_PRESSED -> pressed(event);
      case KeyEvent.KEY_RELEASED -> released(event);
      case KeyEvent.KEY_TYPED -> held && event.getKeyChar() == ' ';
      default -> false;
    };
  }

  private boolean pressed(KeyEvent event) {
    if (event.getKeyCode() != KeyEvent.VK_SPACE || (!held && !mapMeant.getAsBoolean())) {
      return false;
    }
    held = true;
    return true;
  }

  private boolean released(KeyEvent event) {
    if (event.getKeyCode() != KeyEvent.VK_SPACE || !held) {
      return false;
    }
    held = false;
    return true;
  }
}
