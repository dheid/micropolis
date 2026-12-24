package micropolisj.presentation.client.map;

import static com.google.common.base.Preconditions.checkArgument;

import lombok.Setter;
import micropolisj.foundation.view.MapSource;

/**
 * Whether the looping tiles of the maps move, and how often. A map that listens through {@link
 * #gate} hears of no next image while the animation is off, and of only every n-th one at a lower
 * rate, so it repaints less; the city itself goes on as before.
 */
public final class TileAnimation {
  @Setter private boolean on = true;
  private int interval = 1;

  /**
   * Lets the maps show only every {@code ticks}-th next image of the loops, which is all of them
   * for 1. The loops then run that much slower, because a map moves a loop one image per image it
   * shows.
   */
  public void showEvery(int ticks) {
    checkArgument(ticks >= 1, "ticks must be at least 1, was %s", ticks);
    interval = ticks;
  }

  /** The source as the maps that obey this switch listen to it. */
  public MapSource gate(MapSource source) {
    return new MapSource(
        source.tiles(),
        source.overlays(),
        source.sprites(),
        new GatedMapEvents(source.events(), () -> on, () -> interval),
        source.wind());
  }
}
