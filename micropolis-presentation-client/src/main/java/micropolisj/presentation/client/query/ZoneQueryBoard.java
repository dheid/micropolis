package micropolisj.presentation.client.query;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * The answer of the last query, which a card beside its place shows until it is dismissed. Call it
 * on the UI thread only, like the views that listen to it.
 */
public final class ZoneQueryBoard {
  private final List<Runnable> listeners = new ArrayList<>();
  private @Nullable ZoneAnswer shown;

  /** The answer shown, if any. */
  public Optional<ZoneAnswer> answer() {
    return Optional.ofNullable(shown);
  }

  /** Shows {@code next} in place of any earlier answer. */
  public void show(ZoneAnswer next) {
    shown = next;
    notifyListeners();
  }

  /** Closes the answer, if one is shown. */
  public void dismiss() {
    if (shown != null) {
      shown = null;
      notifyListeners();
    }
  }

  /**
   * Closes the answer for the Escape key.
   *
   * @return whether one was shown, so that the key is used up
   */
  public boolean escape() {
    boolean wasShown = shown != null;
    dismiss();
    return wasShown;
  }

  /** Closes the answer because the player chose another tool or used one on the map. */
  public void playerActed() {
    dismiss();
  }

  /** Has {@code listener} called whenever an answer opens or closes; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void notifyListeners() {
    for (Runnable listener : List.copyOf(listeners)) {
      listener.run();
    }
  }
}
