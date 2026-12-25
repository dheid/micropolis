package micropolisj.presentation.client.bestcity;

import static com.google.common.base.Preconditions.checkNotNull;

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

  private Optional<Lead> newest = Optional.empty();

  public void setOn(boolean shown) {
    Optional<Lead> before = lead();
    on = shown;
    tellIfOtherThan(before);
  }

  /** Takes up how the city being played compares now. */
  public void show(Optional<Lead> lead) {
    Optional<Lead> before = lead();
    newest = checkNotNull(lead);
    tellIfOtherThan(before);
  }

  /** What the row says, empty for no row. */
  public Optional<Lead> lead() {
    return on ? newest : Optional.empty();
  }

  /** Has {@code listener} called whenever the row changes; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void tellIfOtherThan(Optional<Lead> before) {
    if (!before.equals(lead())) {
      List.copyOf(listeners).forEach(Runnable::run);
    }
  }
}
