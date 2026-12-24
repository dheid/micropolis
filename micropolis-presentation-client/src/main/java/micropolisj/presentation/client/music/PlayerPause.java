package micropolisj.presentation.client.music;

import java.lang.ref.WeakReference;
import org.jspecify.annotations.Nullable;

/**
 * Tells a pause of the player from a city that is paused from the start, because it was saved so:
 * only a city that has run since it is shown can be paused by the player.
 */
final class PlayerPause {
  private WeakReference<@Nullable Object> lastCity = new WeakReference<>(null);
  private boolean hasRun;

  /** Follows the city that is shown and returns whether the player has paused it. */
  boolean follow(Object city, boolean paused) {
    if (!lastCity.refersTo(city)) {
      lastCity = new WeakReference<>(city);
      hasRun = false;
    }
    hasRun |= !paused;
    return paused && hasRun;
  }
}
