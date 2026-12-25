package micropolisj.presentation.client.score.sharing;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Who wants to hear that what the game says about published results has changed. */
final class ChangeListeners implements Runnable {

  private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

  /** Calls the listener after every change; the result ends the subscription. */
  Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  /** Tells the listeners. */
  @Override
  public void run() {
    listeners.forEach(Runnable::run);
  }
}
