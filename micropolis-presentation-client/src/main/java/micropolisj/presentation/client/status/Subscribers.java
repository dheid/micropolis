package micropolisj.presentation.client.status;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Those who want to hear of every change of the status bar. */
final class Subscribers {
  private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

  /** Calls {@code subscriber} after every change; the result ends the subscription. */
  Runnable add(Runnable subscriber) {
    listeners.add(subscriber);
    return () -> listeners.remove(subscriber);
  }

  void changed() {
    listeners.forEach(Runnable::run);
  }
}
