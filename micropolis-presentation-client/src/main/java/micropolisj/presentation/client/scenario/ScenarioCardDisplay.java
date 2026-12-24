package micropolisj.presentation.client.scenario;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

/**
 * How the window shows the card of the scenario: whether the player asked for it in the classic
 * mode too, and whether it is folded. It outlives the cities.
 */
public final class ScenarioCardDisplay {
  private final List<Runnable> listeners = new ArrayList<>();

  @Getter private boolean shownInClassic;

  @Getter private boolean folded;

  /** Follows the option of the player to see the goal of a scenario. */
  public void showInClassic(boolean shown) {
    if (shown != shownInClassic) {
      shownInClassic = shown;
      notifyListeners();
    }
  }

  /** Folds the card away, or gives it its place back. */
  public void toggleFold() {
    folded = !folded;
    notifyListeners();
  }

  /** Has {@code listener} called whenever something changes; returns the undo. */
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
