package micropolisj.presentation.client.chalk;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

/**
 * The chalk lines on the map and whether the "Chalk Overlay" shows them. A front end subscribes and
 * draws them again after every change. Drawing and erasing show the overlay, so that no stroke is
 * made unseen.
 */
public final class ChalkBoard {
  private final List<ChalkLine> drawn = new ArrayList<>();
  private final List<Runnable> listeners = new ArrayList<>();

  /** Whether the chalk is shown on the map. */
  @Getter private boolean shown = true;

  /** The lines, the one drawn first first. */
  public List<ChalkLine> lines() {
    return List.copyOf(drawn);
  }

  /** Shows the chalk, or hides it without losing it. */
  public void showOverlay(boolean show) {
    shown = show;
    changed();
  }

  /** Removes every line that the eraser at that place touches. */
  public void eraseAt(ChalkPoint centre) {
    shown = true;
    drawn.removeIf(line -> line.touches(centre));
    changed();
  }

  /** Removes all chalk, for another city. */
  public void wipe() {
    drawn.clear();
    changed();
  }

  /** Calls {@code listener} after every change; the result stops that. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  /** Puts the chalk down, which starts a new line. */
  void begin(ChalkPoint point) {
    shown = true;
    drawn.add(new ChalkLine(List.of(point)));
    changed();
  }

  /** Carries the newest line on to that place. */
  void extend(ChalkPoint point) {
    if (!drawn.isEmpty()) {
      drawn.set(drawn.size() - 1, drawn.getLast().extendedBy(point));
      changed();
    }
  }

  void discardNewest() {
    if (!drawn.isEmpty()) {
      drawn.removeLast();
      changed();
    }
  }

  private void changed() {
    List.copyOf(listeners).forEach(Runnable::run);
  }
}
