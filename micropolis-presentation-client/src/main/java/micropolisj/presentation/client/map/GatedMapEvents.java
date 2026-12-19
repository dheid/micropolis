package micropolisj.presentation.client.map;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.MapEventSource;
import micropolisj.foundation.view.MapListener;

/**
 * The events of a map, without the next images of its loops while {@code animated} is false and
 * with only every {@code interval}-th one otherwise.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class GatedMapEvents implements MapEventSource {
  private final MapEventSource source;
  private final BooleanSupplier animated;
  private final IntSupplier interval;
  private final Map<MapListener, MapListener> gated = new HashMap<>();

  @Override
  public void subscribe(MapListener listener) {
    source.subscribe(
        gated.computeIfAbsent(listener, added -> new GatedMapListener(added, animated, interval)));
  }

  @Override
  public void unsubscribe(MapListener listener) {
    MapListener removed = gated.remove(listener);
    if (removed != null) {
      source.unsubscribe(removed);
    }
  }
}
