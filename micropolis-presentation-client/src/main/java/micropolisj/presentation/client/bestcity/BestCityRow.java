package micropolisj.presentation.client.bestcity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.Getter;

/**
 * The row of the evaluation that compares the city with the best one, which the player can switch
 * off. It outlives the cities and holds none. Only the thread of the user interface may use it.
 */
public final class BestCityRow {

  private final List<Runnable> listeners = new ArrayList<>();

  /** Whether the player wants the comparison. */
  @Getter private boolean on = true;

  private Optional<RowText> newest = Optional.empty();

  public void setOn(boolean shown) {
    Optional<RowText> before = line();
    on = shown;
    tellIfOtherThan(before);
  }

  /** Takes up how the city being played compares now. */
  public void show(Optional<? extends RowText> line) {
    Optional<RowText> before = line();
    newest = line.map(RowText.class::cast);
    tellIfOtherThan(before);
  }

  /** What the row says, empty for no row. */
  public Optional<RowText> line() {
    return on ? newest : Optional.empty();
  }

  /** Has {@code listener} called whenever the row changes; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void tellIfOtherThan(Optional<RowText> before) {
    if (!before.equals(line())) {
      List.copyOf(listeners).forEach(Runnable::run);
    }
  }
}
